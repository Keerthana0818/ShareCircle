package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.Exchange;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Exchanges lifecycle and admin/reminder queries.
 */
public class ExchangeDAO {

    private static final String BASE_SELECT =
            "SELECT e.exchange_id, e.request_id, e.resource_id, e.owner_id, e.requester_id, "
            + "e.exchange_status, e.handed_over_at, e.due_date, e.returned_at, e.completed_at, e.created_at, "
            + "r.title AS resource_title, r.resource_type, "
            + "owner_u.full_name AS owner_name, req_u.full_name AS requester_name "
            + "FROM Exchanges e "
            + "JOIN Resources r ON e.resource_id = r.resource_id "
            + "JOIN Users owner_u ON e.owner_id = owner_u.user_id "
            + "JOIN Users req_u ON e.requester_id = req_u.user_id ";

    public int createExchange(Connection conn, int requestId, int resourceId, int ownerId, int requesterId)
            throws SQLException {
        String sql = "INSERT INTO Exchanges (request_id, resource_id, owner_id, requester_id, exchange_status) "
                + "VALUES (?, ?, ?, ?, 'AWAITING_HANDOVER')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, requestId);
            ps.setInt(2, resourceId);
            ps.setInt(3, ownerId);
            ps.setInt(4, requesterId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Exchange findById(int exchangeId) {
        String sql = BASE_SELECT + "WHERE e.exchange_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exchangeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load exchange", e);
        }
    }

    public boolean markLendingHandedOver(Connection conn, int exchangeId, Timestamp dueDate) throws SQLException {
        String sql = "UPDATE Exchanges SET exchange_status = 'IN_PROGRESS', handed_over_at = NOW(), due_date = ? "
                + "WHERE exchange_id = ? AND exchange_status = 'AWAITING_HANDOVER'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, dueDate);
            ps.setInt(2, exchangeId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean markDonationHandedOverAndCompleted(Connection conn, int exchangeId) throws SQLException {
        String sql = "UPDATE Exchanges SET exchange_status = 'COMPLETED', handed_over_at = NOW(), completed_at = NOW() "
                + "WHERE exchange_id = ? AND exchange_status = 'AWAITING_HANDOVER'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exchangeId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean markReturnedAndCompleted(Connection conn, int exchangeId) throws SQLException {
        String sql = "UPDATE Exchanges SET exchange_status = 'COMPLETED', returned_at = NOW(), completed_at = NOW() "
                + "WHERE exchange_id = ? AND exchange_status = 'IN_PROGRESS'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exchangeId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Exchange> findAllForAdmin() {
        String sql = BASE_SELECT + "ORDER BY e.created_at DESC";
        List<Exchange> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list exchanges for admin", e);
        }
    }

    public List<Exchange> findDueSoonForUser(int userId) {
        String sql = BASE_SELECT
                + "WHERE e.exchange_status = 'IN_PROGRESS' AND e.due_date IS NOT NULL "
                + "AND e.due_date <= DATE_ADD(NOW(), INTERVAL 48 HOUR) "
                + "AND (e.owner_id = ? OR e.requester_id = ?)";
        List<Exchange> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check due exchanges", e);
        }
    }

    private Exchange mapRow(ResultSet rs) throws SQLException {
        Exchange e = new Exchange();
        e.setExchangeId(rs.getInt("exchange_id"));
        e.setRequestId(rs.getInt("request_id"));
        e.setResourceId(rs.getInt("resource_id"));
        e.setOwnerId(rs.getInt("owner_id"));
        e.setRequesterId(rs.getInt("requester_id"));
        e.setExchangeStatus(rs.getString("exchange_status"));
        e.setHandedOverAt(rs.getTimestamp("handed_over_at"));
        e.setDueDate(rs.getTimestamp("due_date"));
        e.setReturnedAt(rs.getTimestamp("returned_at"));
        e.setCompletedAt(rs.getTimestamp("completed_at"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setResourceTitle(rs.getString("resource_title"));
        e.setResourceType(rs.getString("resource_type"));
        e.setOwnerName(rs.getString("owner_name"));
        e.setRequesterName(rs.getString("requester_name"));
        return e;
    }
}
