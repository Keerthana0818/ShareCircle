package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.BorrowRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Borrow_Requests and joined exchange lifecycle details.
 */
public class RequestDAO {

    private static final String BASE_SELECT =
            "SELECT br.request_id, br.resource_id, br.requester_id, br.request_type, br.message, br.status, "
            + "br.created_at, br.updated_at, "
            + "r.title AS resource_title, r.resource_type, r.availability AS resource_availability, "
            + "r.location AS resource_location, r.return_period_days, r.owner_id, "
            + "owner_u.full_name AS owner_name, owner_u.phone AS owner_phone, owner_u.community AS owner_community, "
            + "req_u.full_name AS requester_name, req_u.phone AS requester_phone, "
            + "req_u.location AS requester_location, req_u.community AS requester_community, "
            + "req_u.trust_score AS requester_trust_score, req_u.completed_exchanges AS requester_completed_exchanges, "
            + "e.exchange_id, e.exchange_status, e.handed_over_at, e.due_date, e.returned_at, e.completed_at, "
            + "EXISTS(SELECT 1 FROM Reviews rv WHERE rv.exchange_id = e.exchange_id AND rv.reviewer_id = ?) AS reviewed_by_viewer "
            + "FROM Borrow_Requests br "
            + "JOIN Resources r ON br.resource_id = r.resource_id "
            + "JOIN Users owner_u ON r.owner_id = owner_u.user_id "
            + "JOIN Users req_u ON br.requester_id = req_u.user_id "
            + "LEFT JOIN Exchanges e ON br.request_id = e.request_id ";

    public int createRequest(BorrowRequest req) {
        String sql = "INSERT INTO Borrow_Requests (resource_id, requester_id, request_type, message, status) "
                + "VALUES (?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, req.getResourceId());
            ps.setInt(2, req.getRequesterId());
            ps.setString(3, req.getRequestType());
            ps.setString(4, req.getMessage());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    req.setRequestId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create request", e);
        }
    }

    public boolean hasActiveRequest(int resourceId, int requesterId) {
        String sql = "SELECT 1 FROM Borrow_Requests "
                + "WHERE resource_id = ? AND requester_id = ? AND status IN ('PENDING', 'ACCEPTED') LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.setInt(2, requesterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check existing request", e);
        }
    }

    public BorrowRequest findById(int requestId, int viewerUserId) {
        String sql = BASE_SELECT + "WHERE br.request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, viewerUserId);
            ps.setInt(2, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load request", e);
        }
    }

    public List<BorrowRequest> findIncomingForOwner(int ownerId) {
        String sql = BASE_SELECT + "WHERE r.owner_id = ? ORDER BY FIELD(br.status,'PENDING','ACCEPTED','COMPLETED','REJECTED','CANCELLED'), br.created_at DESC";
        return queryList(sql, ownerId, ownerId);
    }

    public List<BorrowRequest> findOutgoingForRequester(int requesterId) {
        String sql = BASE_SELECT + "WHERE br.requester_id = ? ORDER BY br.created_at DESC";
        return queryList(sql, requesterId, requesterId);
    }

    public List<BorrowRequest> findPendingIncomingForOwner(int ownerId) {
        String sql = BASE_SELECT + "WHERE r.owner_id = ? AND br.status = 'PENDING' ORDER BY br.created_at DESC";
        return queryList(sql, ownerId, ownerId);
    }

    public boolean updateStatus(Connection conn, int requestId, String expectedCurrentStatus, String newStatus)
            throws SQLException {
        String sql = "UPDATE Borrow_Requests SET status = ? WHERE request_id = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, requestId);
            ps.setString(3, expectedCurrentStatus);
            return ps.executeUpdate() > 0;
        }
    }

    public void updateStatus(Connection conn, int requestId, String newStatus) throws SQLException {
        String sql = "UPDATE Borrow_Requests SET status = ? WHERE request_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        }
    }

    public List<Integer> findOtherPendingRequesters(Connection conn, int resourceId, int acceptedRequestId)
            throws SQLException {
        String sql = "SELECT requester_id FROM Borrow_Requests WHERE resource_id = ? AND request_id <> ? AND status = 'PENDING'";
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.setInt(2, acceptedRequestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("requester_id"));
                }
            }
        }
        return ids;
    }

    public void rejectOtherPendingForResource(Connection conn, int resourceId, int acceptedRequestId)
            throws SQLException {
        String sql = "UPDATE Borrow_Requests SET status = 'REJECTED' "
                + "WHERE resource_id = ? AND request_id <> ? AND status = 'PENDING'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.setInt(2, acceptedRequestId);
            ps.executeUpdate();
        }
    }

    public int countActiveOutgoing(int requesterId) {
        String sql = "SELECT COUNT(*) FROM Borrow_Requests WHERE requester_id = ? AND status IN ('PENDING', 'ACCEPTED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requesterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count active requests", e);
        }
    }

    public int countPendingIncoming(int ownerId) {
        String sql = "SELECT COUNT(*) FROM Borrow_Requests br "
                + "JOIN Resources r ON br.resource_id = r.resource_id "
                + "WHERE r.owner_id = ? AND br.status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count pending incoming requests", e);
        }
    }

    private List<BorrowRequest> queryList(String sql, int viewerId, int filterUserId) {
        List<BorrowRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, viewerId);
            ps.setInt(2, filterUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to query requests", e);
        }
    }

    private BorrowRequest mapRow(ResultSet rs) throws SQLException {
        BorrowRequest br = new BorrowRequest();
        br.setRequestId(rs.getInt("request_id"));
        br.setResourceId(rs.getInt("resource_id"));
        br.setRequesterId(rs.getInt("requester_id"));
        br.setRequestType(rs.getString("request_type"));
        br.setMessage(rs.getString("message"));
        br.setStatus(rs.getString("status"));
        br.setCreatedAt(rs.getTimestamp("created_at"));
        br.setUpdatedAt(rs.getTimestamp("updated_at"));

        br.setResourceTitle(rs.getString("resource_title"));
        br.setResourceType(rs.getString("resource_type"));
        br.setResourceAvailability(rs.getString("resource_availability"));
        br.setResourceLocation(rs.getString("resource_location"));
        int rp = rs.getInt("return_period_days");
        br.setReturnPeriodDays(rs.wasNull() ? null : rp);
        br.setOwnerId(rs.getInt("owner_id"));
        br.setOwnerName(rs.getString("owner_name"));
        br.setOwnerPhone(rs.getString("owner_phone"));
        br.setOwnerCommunity(rs.getString("owner_community"));

        br.setRequesterName(rs.getString("requester_name"));
        br.setRequesterPhone(rs.getString("requester_phone"));
        br.setRequesterLocation(rs.getString("requester_location"));
        br.setRequesterCommunity(rs.getString("requester_community"));
        br.setRequesterTrustScore(rs.getBigDecimal("requester_trust_score"));
        br.setRequesterCompletedExchanges(rs.getInt("requester_completed_exchanges"));

        int exId = rs.getInt("exchange_id");
        br.setExchangeId(rs.wasNull() ? null : exId);
        br.setExchangeStatus(rs.getString("exchange_status"));
        br.setHandedOverAt(rs.getTimestamp("handed_over_at"));
        br.setDueDate(rs.getTimestamp("due_date"));
        br.setReturnedAt(rs.getTimestamp("returned_at"));
        br.setCompletedAt(rs.getTimestamp("completed_at"));
        br.setReviewedByCurrentUser(rs.getBoolean("reviewed_by_viewer"));
        return br;
    }
}
