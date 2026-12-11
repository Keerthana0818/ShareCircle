package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.CommunityStats;
import com.sharecircle.model.DemandInsight;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object supplying raw SQL metrics for Community Demand Intelligence
 * and platform-wide community impact statistics.
 */
public class InsightsDAO {

    public CommunityStats fetchCommunityStats() {
        CommunityStats stats = new CommunityStats();
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM Users WHERE role = 'USER') AS total_users, "
                + "(SELECT COUNT(*) FROM Users WHERE role = 'USER' AND status = 'ACTIVE') AS active_users, "
                + "(SELECT COUNT(*) FROM Resources WHERE is_removed = FALSE) AS total_resources, "
                + "(SELECT COUNT(*) FROM Resources WHERE is_removed = FALSE AND availability = 'AVAILABLE') AS available_resources, "
                + "(SELECT COUNT(*) FROM Resources WHERE is_removed = FALSE AND resource_type = 'LENDING') AS lending_resources, "
                + "(SELECT COUNT(*) FROM Resources WHERE is_removed = FALSE AND resource_type = 'DONATION') AS donation_resources, "
                + "(SELECT COUNT(*) FROM Borrow_Requests) AS total_requests, "
                + "(SELECT COUNT(*) FROM Borrow_Requests WHERE status = 'PENDING') AS pending_requests, "
                + "(SELECT COUNT(*) FROM Exchanges WHERE exchange_status = 'COMPLETED') AS completed_exchanges, "
                + "(SELECT COUNT(*) FROM Exchanges WHERE exchange_status IN ('AWAITING_HANDOVER', 'IN_PROGRESS')) AS active_exchanges, "
                + "(SELECT COUNT(*) FROM Reports WHERE status = 'OPEN') AS open_reports";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.setTotalUsers(rs.getInt("total_users"));
                stats.setActiveUsers(rs.getInt("active_users"));
                stats.setTotalResources(rs.getInt("total_resources"));
                stats.setAvailableResources(rs.getInt("available_resources"));
                stats.setLendingResources(rs.getInt("lending_resources"));
                stats.setDonationResources(rs.getInt("donation_resources"));
                stats.setTotalRequests(rs.getInt("total_requests"));
                stats.setPendingRequests(rs.getInt("pending_requests"));
                stats.setCompletedExchanges(rs.getInt("completed_exchanges"));
                stats.setActiveExchanges(rs.getInt("active_exchanges"));
                stats.setOpenReports(rs.getInt("open_reports"));
            }
            return stats;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch community statistics", e);
        }
    }

    public List<DemandInsight> fetchResourceDemandRows() {
        String sql = "SELECT r.resource_id, r.title, c.name AS category_name, r.resource_type, r.availability, "
                + "COUNT(br.request_id) AS total_req, "
                + "SUM(CASE WHEN br.status = 'PENDING' THEN 1 ELSE 0 END) AS pending_req, "
                + "SUM(CASE WHEN br.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_req "
                + "FROM Resources r "
                + "JOIN Categories c ON r.category_id = c.category_id "
                + "LEFT JOIN Borrow_Requests br ON r.resource_id = br.resource_id "
                + "WHERE r.is_removed = FALSE "
                + "GROUP BY r.resource_id, r.title, c.name, r.resource_type, r.availability";
        List<DemandInsight> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DemandInsight row = new DemandInsight();
                row.setId(rs.getInt("resource_id"));
                row.setLabel(rs.getString("title"));
                row.setCategoryName(rs.getString("category_name"));
                row.setResourceType(rs.getString("resource_type"));
                row.setRequestCount(rs.getInt("total_req"));
                row.setPendingCount(rs.getInt("pending_req"));
                row.setCompletedCount(rs.getInt("completed_req"));
                row.setAvailableCount("AVAILABLE".equals(rs.getString("availability")) ? 1 : 0);
                row.setTotalSupplyCount(1);
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch resource demand rows", e);
        }
    }
}
