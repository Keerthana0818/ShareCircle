package com.sharecircle.service;

import com.sharecircle.config.DBConnection;
import com.sharecircle.dao.ExchangeDAO;
import com.sharecircle.dao.NotificationDAO;
import com.sharecircle.dao.ReportDAO;
import com.sharecircle.dao.ReviewDAO;
import com.sharecircle.dao.UserDAO;
import com.sharecircle.model.Exchange;
import com.sharecircle.model.Resource;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.util.ValidationUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles post-exchange feedback, trust score calculation, and moderation reporting.
 */
public class TrustService {

    private final ExchangeDAO exchangeDAO = new ExchangeDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public ActionResult<Void> submitReview(int exchangeId, int reviewerId, String ratingStr, String comment) {
        Integer rating = ValidationUtil.parseIntInRange(ratingStr, 1, 5);
        if (rating == null) {
            return ActionResult.fail("Please select a rating between 1 and 5.");
        }
        if (!ValidationUtil.isWithinLength(comment, 4, 500)) {
            return ActionResult.fail("Feedback comment must be between 4 and 500 characters.");
        }

        Exchange exchange = exchangeDAO.findById(exchangeId);
        if (exchange == null) {
            return ActionResult.fail("Exchange record not found.");
        }
        if (!"COMPLETED".equals(exchange.getExchangeStatus())) {
            return ActionResult.fail("You can only review exchanges that have been completed.");
        }

        int revieweeId;
        if (exchange.getOwnerId() == reviewerId) {
            revieweeId = exchange.getRequesterId();
        } else if (exchange.getRequesterId() == reviewerId) {
            revieweeId = exchange.getOwnerId();
        } else {
            return ActionResult.fail("You are not a participant in this exchange.");
        }

        if (reviewDAO.hasReviewed(exchangeId, reviewerId)) {
            return ActionResult.fail("You have already submitted feedback for this exchange.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            reviewDAO.createReview(conn, exchangeId, reviewerId, revieweeId, rating, comment.trim());
            BigDecimal updatedTrust = reviewDAO.calculateAverageRating(conn, revieweeId);
            userDAO.updateTrustScore(conn, revieweeId, updatedTrust);

            conn.commit();
            return ActionResult.ok("Thank you! Your feedback has updated the member's community trust score.");
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            return ActionResult.fail("Failed to save review.");
        } finally {
            DBConnection.closeQuietly(conn);
        }
    }

    public ActionResult<Void> submitReport(int reporterId, Integer resourceId, Integer reportedUserId,
                                           String reason, String details) {
        if (!ValidationUtil.isWithinLength(reason, 3, 120)) {
            return ActionResult.fail("Please choose or enter a valid reason.");
        }
        if (!ValidationUtil.isWithinLength(details, 10, 600)) {
            return ActionResult.fail("Please provide details (10 to 600 characters).");
        }
        if (resourceId == null && reportedUserId == null) {
            return ActionResult.fail("Report target is missing.");
        }

        Integer resolvedReportedUser = reportedUserId;
        if (resourceId != null && resolvedReportedUser == null) {
            Resource res = resourceDAO.findById(resourceId);
            if (res != null) {
                resolvedReportedUser = res.getOwnerId();
            }
        }
        if (resolvedReportedUser != null && resolvedReportedUser == reporterId) {
            return ActionResult.fail("You cannot report your own listing or profile.");
        }

        reportDAO.createReport(reporterId, resourceId, resolvedReportedUser, reason.trim(), details.trim());

        List<Integer> adminIds = userDAO.findAdminIds();
        for (Integer adminId : adminIds) {
            notificationDAO.create(adminId, "ANNOUNCEMENT", "New Community Report",
                    "A member filed a report: " + reason.trim(), "/admin/dashboard");
        }
        return ActionResult.ok("Report submitted. Our moderators will review it promptly.");
    }
}
