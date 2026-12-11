package com.sharecircle.service;

import com.sharecircle.config.DBConnection;
import com.sharecircle.dao.ExchangeDAO;
import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.RequestDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.BorrowRequest;
import com.sharecircle.model.Exchange;
import com.sharecircle.model.Resource;
import com.sharecircle.model.User;
import com.sharecircle.util.ValidationUtil;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Manages borrowing/donation requests, atomic resource reservation,
 * handover, and return completion workflows.
 */
public class RequestExchangeService {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final ExchangeDAO exchangeDAO = new ExchangeDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final UserDAO userDAO = new UserDAO();

    public ActionResult<Void> submitRequest(User requester, int resourceId, String message) {
        if (!ValidationUtil.isWithinLength(message, 5, 500)) {
            return ActionResult.fail("Please include a short message (5 to 500 characters) explaining your request.");
        }
        Resource resource = resourceDAO.findById(resourceId);
        if (resource == null) {
            return ActionResult.fail("Resource does not exist or has been removed.");
        }
        if (resource.getOwnerId() == requester.getUserId()) {
            return ActionResult.fail("You cannot request your own listed resource.");
        }
        if (!resource.isAvailable()) {
            return ActionResult.fail("This resource is currently reserved or unavailable.");
        }
        if (requestDAO.hasActiveRequest(resourceId, requester.getUserId())) {
            return ActionResult.fail("You already have an active request for this resource.");
        }

        BorrowRequest req = new BorrowRequest();
        req.setResourceId(resourceId);
        req.setRequesterId(requester.getUserId());
        req.setRequestType("DONATION".equals(resource.getResourceType()) ? "DONATION" : "BORROW");
        req.setMessage(message.trim());
        requestDAO.createRequest(req);

        notificationDAO.create(
                resource.getOwnerId(),
                "REQUEST_NEW",
                "New " + ("DONATION".equals(req.getRequestType()) ? "Donation" : "Borrow") + " Request",
                requester.getFullName() + " requested \"" + resource.getTitle() + "\".",
                "/my-resources"
        );
        return ActionResult.ok("Your request has been sent to " + resource.getOwnerName() + ".");
    }

    public ActionResult<Void> cancelRequest(int requestId, int requesterId) {
        BorrowRequest req = requestDAO.findById(requestId, requesterId);
        if (req == null || req.getRequesterId() != requesterId) {
            return ActionResult.fail("Request not found or unauthorized.");
        }
        if (!"PENDING".equals(req.getStatus())) {
            return ActionResult.fail("Only pending requests can be cancelled.");
        }
        try (Connection conn = DBConnection.getConnection()) {
            boolean updated = requestDAO.updateStatus(conn, requestId, "PENDING", "CANCELLED");
            return updated
                    ? ActionResult.ok("Request cancelled.")
                    : ActionResult.fail("Unable to cancel request.");
        } catch (SQLException e) {
            return ActionResult.fail("Database error while cancelling request.");
        }
    }

    public ActionResult<Void> acceptRequest(int requestId, int ownerId) {
        BorrowRequest req = requestDAO.findById(requestId, ownerId);
        if (req == null || req.getOwnerId() != ownerId) {
            return ActionResult.fail("Request not found or unauthorized.");
        }
        if (!"PENDING".equals(req.getStatus())) {
            return ActionResult.fail("Only pending requests can be accepted.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Atomic guard against double reservation
            boolean reserved = resourceDAO.reserveIfAvailable(conn, req.getResourceId());
            if (!reserved) {
                conn.rollback();
                return ActionResult.fail("This resource is already reserved or unavailable and cannot be double-booked.");
            }

            boolean accepted = requestDAO.updateStatus(conn, requestId, "PENDING", "ACCEPTED");
            if (!accepted) {
                conn.rollback();
                return ActionResult.fail("Request status changed before acceptance.");
            }

            exchangeDAO.createExchange(conn, requestId, req.getResourceId(), ownerId, req.getRequesterId());

            List<Integer> otherRequesters = requestDAO.findOtherPendingRequesters(conn, req.getResourceId(), requestId);
            requestDAO.rejectOtherPendingForResource(conn, req.getResourceId(), requestId);

            notificationDAO.create(
                    conn,
                    req.getRequesterId(),
                    "REQUEST_ACCEPTED",
                    "Request Accepted",
                    req.getOwnerName() + " accepted your request for \"" + req.getResourceTitle() + "\". Coordinate pickup details!",
                    "/my-requests"
            );

            for (Integer otherId : otherRequesters) {
                notificationDAO.create(
                        conn,
                        otherId,
                        "REQUEST_REJECTED",
                        "Request Unavailable",
                        "\"" + req.getResourceTitle() + "\" was reserved for another community member.",
                        "/my-requests"
                );
            }

            conn.commit();
            return ActionResult.ok("Request accepted and resource reserved for " + req.getRequesterName() + ".");
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            return ActionResult.fail("Failed to accept request due to a database error.");
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public ActionResult<Void> rejectRequest(int requestId, int ownerId) {
        BorrowRequest req = requestDAO.findById(requestId, ownerId);
        if (req == null || req.getOwnerId() != ownerId) {
            return ActionResult.fail("Request not found or unauthorized.");
        }
        if (!"PENDING".equals(req.getStatus())) {
            return ActionResult.fail("Only pending requests can be rejected.");
        }
        try (Connection conn = DBConnection.getConnection()) {
            boolean updated = requestDAO.updateStatus(conn, requestId, "PENDING", "REJECTED");
            if (!updated) {
                return ActionResult.fail("Could not reject request.");
            }
            notificationDAO.create(
                    conn,
                    req.getRequesterId(),
                    "REQUEST_REJECTED",
                    "Request Declined",
                    req.getOwnerName() + " could not fulfill your request for \"" + req.getResourceTitle() + "\".",
                    "/my-requests"
            );
            return ActionResult.ok("Request declined.");
        } catch (SQLException e) {
            return ActionResult.fail("Database error while rejecting request.");
        }
    }

    public ActionResult<Void> markHandedOver(int exchangeId, int ownerId) {
        Exchange exchange = exchangeDAO.findById(exchangeId);
        if (exchange == null || exchange.getOwnerId() != ownerId) {
            return ActionResult.fail("Exchange not found or unauthorized.");
        }
        if (!"AWAITING_HANDOVER".equals(exchange.getExchangeStatus())) {
            return ActionResult.fail("This exchange has already been handed over.");
        }
        Resource resource = resourceDAO.findById(exchange.getResourceId());
        boolean isDonation = resource != null && "DONATION".equals(resource.getResourceType());

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (isDonation) {
                if (!exchangeDAO.markDonationHandedOverAndCompleted(conn, exchangeId)) {
                    conn.rollback();
                    return ActionResult.fail("Could not complete donation handover.");
                }
                requestDAO.updateStatus(conn, exchange.getRequestId(), "COMPLETED");
                resourceDAO.updateAvailability(conn, exchange.getResourceId(), "UNAVAILABLE");
                userDAO.incrementCompletedExchanges(conn, exchange.getOwnerId());
                userDAO.incrementCompletedExchanges(conn, exchange.getRequesterId());

                notificationDAO.create(conn, exchange.getRequesterId(), "EXCHANGE_COMPLETED",
                        "Donation Completed",
                        "Your donation pickup for \"" + exchange.getResourceTitle() + "\" is complete! Share feedback in My Requests.",
                        "/my-requests");
                notificationDAO.create(conn, exchange.getOwnerId(), "EXCHANGE_COMPLETED",
                        "Donation Completed",
                        "Thank you for donating \"" + exchange.getResourceTitle() + "\" to the community!",
                        "/my-resources");

                conn.commit();
                return ActionResult.ok("Donation marked as handed over and exchange completed!");
            } else {
                int days = (resource != null && resource.getReturnPeriodDays() != null)
                        ? resource.getReturnPeriodDays() : 14;
                Timestamp dueDate = Timestamp.from(Instant.now().plus(days, ChronoUnit.DAYS));
                if (!exchangeDAO.markLendingHandedOver(conn, exchangeId, dueDate)) {
                    conn.rollback();
                    return ActionResult.fail("Could not mark item as handed over.");
                }
                resourceDAO.updateAvailability(conn, exchange.getResourceId(), "UNAVAILABLE");
                notificationDAO.create(conn, exchange.getRequesterId(), "RETURN_REMINDER",
                        "Item Handed Over",
                        "You received \"" + exchange.getResourceTitle() + "\". Please return it within " + days + " days.",
                        "/my-requests");

                conn.commit();
                return ActionResult.ok("Marked as handed over! Return period: " + days + " days.");
            }
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            return ActionResult.fail("Database error updating handover status.");
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public ActionResult<Void> markReturned(int exchangeId, int ownerId) {
        Exchange exchange = exchangeDAO.findById(exchangeId);
        if (exchange == null || exchange.getOwnerId() != ownerId) {
            return ActionResult.fail("Exchange not found or unauthorized.");
        }
        if (!"IN_PROGRESS".equals(exchange.getExchangeStatus())) {
            return ActionResult.fail("Only in-progress borrowed items can be marked returned.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (!exchangeDAO.markReturnedAndCompleted(conn, exchangeId)) {
                conn.rollback();
                return ActionResult.fail("Unable to mark item returned.");
            }
            requestDAO.updateStatus(conn, exchange.getRequestId(), "COMPLETED");
            resourceDAO.updateAvailability(conn, exchange.getResourceId(), "AVAILABLE");
            userDAO.incrementCompletedExchanges(conn, exchange.getOwnerId());
            userDAO.incrementCompletedExchanges(conn, exchange.getRequesterId());

            notificationDAO.create(conn, exchange.getRequesterId(), "EXCHANGE_COMPLETED",
                    "Exchange Completed",
                    "Return of \"" + exchange.getResourceTitle() + "\" confirmed! You can now leave feedback.",
                    "/my-requests");
            notificationDAO.create(conn, exchange.getOwnerId(), "EXCHANGE_COMPLETED",
                    "Resource Returned",
                    "\"" + exchange.getResourceTitle() + "\" is marked returned and available for sharing again.",
                    "/my-resources");

            conn.commit();
            return ActionResult.ok("Resource marked as returned and listing is available again!");
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            return ActionResult.fail("Database error while completing return.");
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }
}
