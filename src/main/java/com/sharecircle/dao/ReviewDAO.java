package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.Review;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for post-exchange Reviews and trust score computation.
 */
public class ReviewDAO {

    public boolean hasReviewed(int exchangeId, int reviewerId) {
        String sql = "SELECT 1 FROM Reviews WHERE exchange_id = ? AND reviewer_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exchangeId);
            ps.setInt(2, reviewerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to verify review status", e);
        }
    }

    public void createReview(Connection conn, int exchangeId, int reviewerId, int revieweeId, int rating, String comment)
            throws SQLException {
        String sql = "INSERT INTO Reviews (exchange_id, reviewer_id, reviewee_id, rating, comment) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exchangeId);
            ps.setInt(2, reviewerId);
            ps.setInt(3, revieweeId);
            ps.setInt(4, rating);
            ps.setString(5, comment);
            ps.executeUpdate();
        }
    }

    public BigDecimal calculateAverageRating(Connection conn, int userId) throws SQLException {
        String sql = "SELECT AVG(rating) AS avg_rating, COUNT(*) AS cnt FROM Reviews WHERE reviewee_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt("cnt") > 0) {
                    return BigDecimal.valueOf(rs.getDouble("avg_rating")).setScale(2, RoundingMode.HALF_UP);
                }
                return new BigDecimal("5.00");
            }
        }
    }

    public List<Review> findForReviewee(int revieweeId) {
        String sql = "SELECT rv.review_id, rv.exchange_id, rv.reviewer_id, rv.reviewee_id, rv.rating, rv.comment, rv.created_at, "
                + "u.full_name AS reviewer_name, r.title AS resource_title "
                + "FROM Reviews rv "
                + "JOIN Users u ON rv.reviewer_id = u.user_id "
                + "JOIN Exchanges e ON rv.exchange_id = e.exchange_id "
                + "JOIN Resources r ON e.resource_id = r.resource_id "
                + "WHERE rv.reviewee_id = ? ORDER BY rv.created_at DESC";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, revieweeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review rv = new Review();
                    rv.setReviewId(rs.getInt("review_id"));
                    rv.setExchangeId(rs.getInt("exchange_id"));
                    rv.setReviewerId(rs.getInt("reviewer_id"));
                    rv.setRevieweeId(rs.getInt("reviewee_id"));
                    rv.setRating(rs.getInt("rating"));
                    rv.setComment(rs.getString("comment"));
                    rv.setCreatedAt(rs.getTimestamp("created_at"));
                    rv.setReviewerName(rs.getString("reviewer_name"));
                    rv.setResourceTitle(rs.getString("resource_title"));
                    list.add(rv);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch user reviews", e);
        }
    }
}
