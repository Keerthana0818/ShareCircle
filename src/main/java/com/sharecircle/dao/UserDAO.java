package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.User;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Users table operations.
 */
public class UserDAO {

    private static final String BASE_SELECT =
            "SELECT user_id, full_name, email, password_hash, phone, location, community, "
            + "role, status, trust_score, completed_exchanges, created_at FROM Users ";

    public int createUser(User user) {
        String sql = "INSERT INTO Users (full_name, email, password_hash, phone, location, community, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getLocation());
            ps.setString(6, user.getCommunity());
            ps.setString(7, user.getRole());
            ps.setString(8, user.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    user.setUserId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create user", e);
        }
    }

    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM Users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to check duplicate email", e);
        }
    }

    public User findByEmail(String email) {
        String sql = BASE_SELECT + "WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by email", e);
        }
    }

    public User findById(int userId) {
        String sql = BASE_SELECT + "WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find user by ID", e);
        }
    }

    public boolean updateProfile(User user) {
        String sql = "UPDATE Users SET full_name = ?, phone = ?, location = ?, community = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getLocation());
            ps.setString(4, user.getCommunity());
            ps.setInt(5, user.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update user profile", e);
        }
    }

    public boolean updatePasswordHash(int userId, String passwordHash) {
        String sql = "UPDATE Users SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update password", e);
        }
    }

    public boolean updateStatus(int userId, String status) {
        String sql = "UPDATE Users SET status = ? WHERE user_id = ? AND role <> 'ADMIN'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update user status", e);
        }
    }

    public void incrementCompletedExchanges(Connection conn, int userId) throws SQLException {
        String sql = "UPDATE Users SET completed_exchanges = completed_exchanges + 1 WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public void updateTrustScore(Connection conn, int userId, BigDecimal trustScore) throws SQLException {
        String sql = "UPDATE Users SET trust_score = ? WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, trustScore);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public List<User> findAllUsers() {
        String sql = BASE_SELECT + "ORDER BY created_at DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list users", e);
        }
    }

    public List<Integer> findAllActiveUserIds() {
        String sql = "SELECT user_id FROM Users WHERE status = 'ACTIVE' AND role = 'USER'";
        List<Integer> ids = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("user_id"));
            }
            return ids;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load active user IDs", e);
        }
    }

    public List<Integer> findAdminIds() {
        String sql = "SELECT user_id FROM Users WHERE role = 'ADMIN' AND status = 'ACTIVE'";
        List<Integer> ids = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("user_id"));
            }
            return ids;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load admin IDs", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setPhone(rs.getString("phone"));
        u.setLocation(rs.getString("location"));
        u.setCommunity(rs.getString("community"));
        u.setRole(rs.getString("role"));
        u.setStatus(rs.getString("status"));
        u.setTrustScore(rs.getBigDecimal("trust_score"));
        u.setCompletedExchanges(rs.getInt("completed_exchanges"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}
