package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.Notification;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Notifications.
 */
public class NotificationDAO {

    public void create(Connection conn, int userId, String type, String title, String message, String linkUrl)
            throws SQLException {
        String sql = "INSERT INTO Notifications (user_id, type, title, message, link_url) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setString(3, title);
            ps.setString(4, message);
            ps.setString(5, linkUrl);
            ps.executeUpdate();
        }
    }

    public void create(int userId, String type, String title, String message, String linkUrl) {
        try (Connection conn = DBConnection.getConnection()) {
            create(conn, userId, type, title, message, linkUrl);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create notification", e);
        }
    }

    public List<Notification> findByUser(int userId, int limit) {
        String sql = "SELECT notification_id, user_id, type, title, message, link_url, is_read, created_at "
                + "FROM Notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setNotificationId(rs.getInt("notification_id"));
                    n.setUserId(rs.getInt("user_id"));
                    n.setType(rs.getString("type"));
                    n.setTitle(rs.getString("title"));
                    n.setMessage(rs.getString("message"));
                    n.setLinkUrl(rs.getString("link_url"));
                    n.setRead(rs.getBoolean("is_read"));
                    n.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(n);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch notifications", e);
        }
    }

    public int countUnread(int userId) {
        String sql = "SELECT COUNT(*) FROM Notifications WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count unread notifications", e);
        }
    }

    public boolean markAsRead(int notificationId, int userId) {
        String sql = "UPDATE Notifications SET is_read = TRUE WHERE notification_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to mark notification read", e);
        }
    }

    public void markAllAsRead(int userId) {
        String sql = "UPDATE Notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to mark all notifications read", e);
        }
    }

    public boolean hasRecentReminder(int userId, String messageToken) {
        String sql = "SELECT 1 FROM Notifications WHERE user_id = ? AND type = 'RETURN_REMINDER' "
                + "AND message LIKE ? AND created_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, "%" + messageToken + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check recent return reminders", e);
        }
    }
}
