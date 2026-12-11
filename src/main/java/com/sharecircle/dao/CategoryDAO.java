package com.sharecircle.dao;

import com.sharecircle.config.DBConnection;
import com.sharecircle.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Categories.
 */
public class CategoryDAO {

    public List<Category> findAll() {
        String sql = "SELECT category_id, name, description, icon_key FROM Categories ORDER BY category_id ASC";
        List<Category> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("icon_key")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load categories", e);
        }
    }

    public Category findById(int categoryId) {
        String sql = "SELECT category_id, name, description, icon_key FROM Categories WHERE category_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Category(
                            rs.getInt("category_id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("icon_key")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load category", e);
        }
    }
}
