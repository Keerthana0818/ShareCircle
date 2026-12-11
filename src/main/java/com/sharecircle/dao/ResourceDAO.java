package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.Resource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for Resources listing, search, filtering, and availability locking.
 */
public class ResourceDAO {

    private static final String BASE_JOIN_SELECT =
            "SELECT r.resource_id, r.owner_id, r.category_id, r.title, r.description, "
            + "r.item_condition, r.resource_type, r.availability, r.location, r.return_period_days, "
            + "r.is_removed, r.view_count, r.created_at, r.updated_at, "
            + "c.name AS category_name, c.icon_key AS category_icon, "
            + "u.full_name AS owner_name, u.location AS owner_location, u.community AS owner_community, "
            + "u.trust_score AS owner_trust_score, u.completed_exchanges AS owner_completed_exchanges, "
            + "(SELECT COUNT(*) FROM Borrow_Requests br WHERE br.resource_id = r.resource_id) AS total_requests "
            + "FROM Resources r "
            + "JOIN Categories c ON r.category_id = c.category_id "
            + "JOIN Users u ON r.owner_id = u.user_id ";

    public int create(Resource r) {
        String sql = "INSERT INTO Resources (owner_id, category_id, title, description, item_condition, "
                + "resource_type, availability, location, return_period_days) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getOwnerId());
            ps.setInt(2, r.getCategoryId());
            ps.setString(3, r.getTitle());
            ps.setString(4, r.getDescription());
            ps.setString(5, r.getItemCondition());
            ps.setString(6, r.getResourceType());
            ps.setString(7, r.getAvailability());
            ps.setString(8, r.getLocation());
            if (r.getReturnPeriodDays() == null) {
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(9, r.getReturnPeriodDays());
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    r.setResourceId(id);
                    return id;
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to create resource", e);
        }
    }

    public boolean update(Resource r) {
        String sql = "UPDATE Resources SET category_id = ?, title = ?, description = ?, item_condition = ?, "
                + "resource_type = ?, availability = ?, location = ?, return_period_days = ? "
                + "WHERE resource_id = ? AND owner_id = ? AND is_removed = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getCategoryId());
            ps.setString(2, r.getTitle());
            ps.setString(3, r.getDescription());
            ps.setString(4, r.getItemCondition());
            ps.setString(5, r.getResourceType());
            ps.setString(6, r.getAvailability());
            ps.setString(7, r.getLocation());
            if (r.getReturnPeriodDays() == null) {
                ps.setNull(8, Types.INTEGER);
            } else {
                ps.setInt(8, r.getReturnPeriodDays());
            }
            ps.setInt(9, r.getResourceId());
            ps.setInt(10, r.getOwnerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update resource", e);
        }
    }

    public boolean toggleAvailability(int resourceId, int ownerId, String availability) {
        String sql = "UPDATE Resources SET availability = ? "
                + "WHERE resource_id = ? AND owner_id = ? AND is_removed = FALSE AND availability <> 'RESERVED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, availability);
            ps.setInt(2, resourceId);
            ps.setInt(3, ownerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update availability", e);
        }
    }

    public boolean softDeleteByOwner(int resourceId, int ownerId) {
        String sql = "UPDATE Resources SET is_removed = TRUE, availability = 'UNAVAILABLE' "
                + "WHERE resource_id = ? AND owner_id = ? AND availability <> 'RESERVED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.setInt(2, ownerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to remove resource", e);
        }
    }

    public boolean removeByAdmin(int resourceId) {
        String sql = "UPDATE Resources SET is_removed = TRUE, availability = 'UNAVAILABLE' WHERE resource_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to remove resource by admin", e);
        }
    }

    public boolean reserveIfAvailable(Connection conn, int resourceId) throws SQLException {
        String sql = "UPDATE Resources SET availability = 'RESERVED' "
                + "WHERE resource_id = ? AND availability = 'AVAILABLE' AND is_removed = FALSE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            return ps.executeUpdate() > 0;
        }
    }

    public void updateAvailability(Connection conn, int resourceId, String availability) throws SQLException {
        String sql = "UPDATE Resources SET availability = ? WHERE resource_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, availability);
            ps.setInt(2, resourceId);
            ps.executeUpdate();
        }
    }

    public Resource findById(int resourceId) {
        String sql = BASE_JOIN_SELECT + "WHERE r.resource_id = ? AND r.is_removed = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find resource", e);
        }
    }

    public void incrementViewCount(int resourceId) {
        String sql = "UPDATE Resources SET view_count = view_count + 1 WHERE resource_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to increment view count", e);
        }
    }

    public List<Resource> searchResources(String keyword, Integer categoryId, String location,
                                          String availability, String resourceType) {
        StringBuilder sql = new StringBuilder(BASE_JOIN_SELECT);
        sql.append("WHERE r.is_removed = FALSE AND u.status = 'ACTIVE' ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (LOWER(r.title) LIKE ? OR LOWER(r.description) LIKE ?) ");
            String pattern = "%" + keyword.toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (categoryId != null) {
            sql.append("AND r.category_id = ? ");
            params.add(categoryId);
        }
        if (location != null && !location.isEmpty()) {
            sql.append("AND LOWER(r.location) LIKE ? ");
            params.add("%" + location.toLowerCase() + "%");
        }
        if (availability != null && !availability.isEmpty()) {
            sql.append("AND r.availability = ? ");
            params.add(availability);
        }
        if (resourceType != null && !resourceType.isEmpty()) {
            sql.append("AND r.resource_type = ? ");
            params.add(resourceType);
        }
        sql.append("ORDER BY (r.availability = 'AVAILABLE') DESC, r.created_at DESC");

        List<Resource> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to search resources", e);
        }
    }

    public List<Resource> findByOwner(int ownerId) {
        String sql = BASE_JOIN_SELECT + "WHERE r.owner_id = ? AND r.is_removed = FALSE ORDER BY r.created_at DESC";
        List<Resource> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load user resources", e);
        }
    }

    public List<Resource> findFeatured(int limit) {
        String sql = BASE_JOIN_SELECT
                + "WHERE r.is_removed = FALSE AND r.availability = 'AVAILABLE' AND u.status = 'ACTIVE' "
                + "ORDER BY r.view_count DESC, u.trust_score DESC LIMIT ?";
        return queryWithLimit(sql, limit);
    }

    public List<Resource> findRecent(int limit) {
        String sql = BASE_JOIN_SELECT
                + "WHERE r.is_removed = FALSE AND u.status = 'ACTIVE' "
                + "ORDER BY r.created_at DESC LIMIT ?";
        return queryWithLimit(sql, limit);
    }

    public List<Resource> findAllForAdmin() {
        String sql = BASE_JOIN_SELECT + "ORDER BY r.is_removed ASC, r.created_at DESC";
        List<Resource> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to list all resources for admin", e);
        }
    }

    public List<Resource> findByIdsOrdered(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
        }
        String sql = BASE_JOIN_SELECT + "WHERE r.is_removed = FALSE AND r.resource_id IN (" + placeholders + ")";
        Map<Integer, Resource> byId = new HashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resource r = mapRow(rs);
                    byId.put(r.getResourceId(), r);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch recently viewed resources", e);
        }
        List<Resource> ordered = new ArrayList<>();
        for (Integer id : ids) {
            Resource r = byId.get(id);
            if (r != null) ordered.add(r);
        }
        return ordered;
    }

    public List<String> findDistinctLocations() {
        String sql = "SELECT DISTINCT location FROM Resources WHERE is_removed = FALSE ORDER BY location ASC";
        List<String> locations = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                locations.add(rs.getString("location"));
            }
            return locations;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch resource locations", e);
        }
    }

    public int countByOwner(int ownerId) {
        String sql = "SELECT COUNT(*) FROM Resources WHERE owner_id = ? AND is_removed = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count owner resources", e);
        }
    }

    private List<Resource> queryWithLimit(String sql, int limit) {
        List<Resource> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch resources", e);
        }
    }

    private Resource mapRow(ResultSet rs) throws SQLException {
        Resource r = new Resource();
        r.setResourceId(rs.getInt("resource_id"));
        r.setOwnerId(rs.getInt("owner_id"));
        r.setCategoryId(rs.getInt("category_id"));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setItemCondition(rs.getString("item_condition"));
        r.setResourceType(rs.getString("resource_type"));
        r.setAvailability(rs.getString("availability"));
        r.setLocation(rs.getString("location"));
        int rp = rs.getInt("return_period_days");
        r.setReturnPeriodDays(rs.wasNull() ? null : rp);
        r.setRemoved(rs.getBoolean("is_removed"));
        r.setViewCount(rs.getInt("view_count"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setUpdatedAt(rs.getTimestamp("updated_at"));
        r.setCategoryName(rs.getString("category_name"));
        r.setCategoryIcon(rs.getString("category_icon"));
        r.setOwnerName(rs.getString("owner_name"));
        r.setOwnerLocation(rs.getString("owner_location"));
        r.setOwnerCommunity(rs.getString("owner_community"));
        r.setOwnerTrustScore(rs.getBigDecimal("owner_trust_score"));
        r.setOwnerCompletedExchanges(rs.getInt("owner_completed_exchanges"));
        r.setTotalRequests(rs.getInt("total_requests"));
        return r;
    }
}
