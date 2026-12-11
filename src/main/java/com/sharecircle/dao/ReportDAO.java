package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.Report;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for community moderation Reports.
 */
public class ReportDAO {

    public void createReport(int reporterId, Integer resourceId, Integer reportedUserId, String reason, String details) {
        String sql = "INSERT INTO Reports (reporter_id, resource_id, reported_user_id, reason, details, status) "
                + "VALUES (?, ?, ?, ?, ?, 'OPEN')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reporterId);
            if (resourceId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, resourceId);
            if (reportedUserId == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, reportedUserId);
            ps.setString(4, reason);
            ps.setString(5, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to submit report", e);
        }
    }

    public List<Report> findAllReports() {
        String sql = "SELECT rp.report_id, rp.reporter_id, rp.resource_id, rp.reported_user_id, "
                + "rp.reason, rp.details, rp.status, rp.admin_note, rp.created_at, rp.resolved_at, "
                + "rep_u.full_name AS reporter_name, r.title AS resource_title, target_u.full_name AS reported_user_name "
                + "FROM Reports rp "
                + "JOIN Users rep_u ON rp.reporter_id = rep_u.user_id "
                + "LEFT JOIN Resources r ON rp.resource_id = r.resource_id "
                + "LEFT JOIN Users target_u ON rp.reported_user_id = target_u.user_id "
                + "ORDER BY FIELD(rp.status, 'OPEN', 'RESOLVED', 'DISMISSED'), rp.created_at DESC";
        List<Report> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Report rp = new Report();
                rp.setReportId(rs.getInt("report_id"));
                rp.setReporterId(rs.getInt("reporter_id"));
                int resId = rs.getInt("resource_id");
                rp.setResourceId(rs.wasNull() ? null : resId);
                int targetId = rs.getInt("reported_user_id");
                rp.setReportedUserId(rs.wasNull() ? null : targetId);
                rp.setReason(rs.getString("reason"));
                rp.setDetails(rs.getString("details"));
                rp.setStatus(rs.getString("status"));
                rp.setAdminNote(rs.getString("admin_note"));
                rp.setCreatedAt(rs.getTimestamp("created_at"));
                rp.setResolvedAt(rs.getTimestamp("resolved_at"));
                rp.setReporterName(rs.getString("reporter_name"));
                rp.setResourceTitle(rs.getString("resource_title"));
                rp.setReportedUserName(rs.getString("reported_user_name"));
                list.add(rp);
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load reports", e);
        }
    }

    public boolean resolveReport(int reportId, String status, String adminNote) {
        String sql = "UPDATE Reports SET status = ?, admin_note = ?, resolved_at = NOW() WHERE report_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, adminNote);
            ps.setInt(3, reportId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to resolve report", e);
        }
    }
}
