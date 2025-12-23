package com.example.wonderlandtoystore.dao;

import com.example.wonderlandtoystore.models.Toy;
import com.example.wonderlandtoystore.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Toy operations.
 */
public class ToyDAO {

    /**
     * Creates a new toy.
     *
     * @param toy Toy object with all details
     * @return the generated toy ID, or -1 if creation failed
     */
    public int createToy(Toy toy) {
        String sql = "INSERT INTO toys (toy_name, description, price, stock_quantity, category_id, image_url) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, toy.getToyName());
            pstmt.setString(2, toy.getDescription());
            pstmt.setBigDecimal(3, toy.getPrice());
            pstmt.setInt(4, toy.getStockQuantity());
            pstmt.setInt(5, toy.getCategoryId());
            pstmt.setString(6, toy.getImageUrl());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int toyId = generatedKeys.getInt(1);
                        toy.setToyId(toyId);
                        System.out.println("Toy created successfully with ID: " + toyId);
                        return toyId;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating toy: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Gets all toys.
     */
    public List<Toy> getAllToys() {
        List<Toy> toys = new ArrayList<>();
        String sql = "SELECT t.toy_id, t.toy_name, t.description, t.price, t.stock_quantity, " +
                "t.category_id, c.category_name, t.image_url, t.created_at, t.updated_at " +
                "FROM toys t " +
                "LEFT JOIN categories c ON t.category_id = c.category_id " +
                "ORDER BY t.toy_name";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                toys.add(extractToyFromResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error getting all toys: " + e.getMessage());
            e.printStackTrace();
        }
        return toys;
    }

    /**
     * Gets toys by category.
     */
    public List<Toy> getToysByCategory(int categoryId) {
        List<Toy> toys = new ArrayList<>();
        String sql = "SELECT t.toy_id, t.toy_name, t.description, t.price, t.stock_quantity, " +
                "t.category_id, c.category_name, t.image_url, t.created_at, t.updated_at " +
                "FROM toys t " +
                "LEFT JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.category_id = ? " +
                "ORDER BY t.toy_name";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    toys.add(extractToyFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting toys by category: " + e.getMessage());
            e.printStackTrace();
        }
        return toys;
    }

    /**
     * Searches toys by name.
     */
    public List<Toy> searchToysByName(String searchTerm) {
        List<Toy> toys = new ArrayList<>();
        String sql = "SELECT t.toy_id, t.toy_name, t.description, t.price, t.stock_quantity, " +
                "t.category_id, c.category_name, t.image_url, t.created_at, t.updated_at " +
                "FROM toys t " +
                "LEFT JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.toy_name LIKE ? " +
                "ORDER BY t.toy_name";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + searchTerm + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    toys.add(extractToyFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error searching toys by name: " + e.getMessage());
            e.printStackTrace();
        }
        return toys;
    }

    /**
     * Finds a toy by ID.
     */
    public Toy findById(int toyId) {
        String sql = "SELECT t.toy_id, t.toy_name, t.description, t.price, t.stock_quantity, " +
                "t.category_id, c.category_name, t.image_url, t.created_at, t.updated_at " +
                "FROM toys t " +
                "LEFT JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.toy_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, toyId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractToyFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding toy by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Updates a toy.
     */
    public boolean updateToy(Toy toy) {
        String sql = "UPDATE toys SET toy_name = ?, description = ?, price = ?, " +
                "stock_quantity = ?, category_id = ?, image_url = ? " +
                "WHERE toy_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, toy.getToyName());
            pstmt.setString(2, toy.getDescription());
            pstmt.setBigDecimal(3, toy.getPrice());
            pstmt.setInt(4, toy.getStockQuantity());
            pstmt.setInt(5, toy.getCategoryId());
            pstmt.setString(6, toy.getImageUrl());
            pstmt.setInt(7, toy.getToyId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating toy: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates stock quantity.
     */
    public boolean updateStock(int toyId, int quantity) {
        String sql = "UPDATE toys SET stock_quantity = ? WHERE toy_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantity);
            pstmt.setInt(2, toyId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Decrements toy stock.
     */
    public boolean decrementStock(int toyId, int quantity) {
        String sql = "UPDATE toys SET stock_quantity = stock_quantity - ? " +
                "WHERE toy_id = ? AND stock_quantity >= ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantity);
            pstmt.setInt(2, toyId);
            pstmt.setInt(3, quantity);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error decrementing stock: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Deletes a toy.
     */
    public boolean deleteToy(int toyId) {
        String sql = "DELETE FROM toys WHERE toy_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, toyId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting toy: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets toys with low stock.
     */
    public List<Toy> getLowStockToys(int threshold) {
        List<Toy> toys = new ArrayList<>();
        String sql = "SELECT t.toy_id, t.toy_name, t.description, t.price, t.stock_quantity, " +
                "t.category_id, c.category_name, t.image_url, t.created_at, t.updated_at " +
                "FROM toys t " +
                "LEFT JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.stock_quantity > 0 AND t.stock_quantity <= ? " +
                "ORDER BY t.stock_quantity ASC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, threshold);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    toys.add(extractToyFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting low stock toys: " + e.getMessage());
            e.printStackTrace();
        }
        return toys;
    }

    /**
     * Gets out-of-stock toys.
     */
    public List<Toy> getOutOfStockToys() {
        List<Toy> toys = new ArrayList<>();
        String sql = "SELECT t.toy_id, t.toy_name, t.description, t.price, t.stock_quantity, " +
                "t.category_id, c.category_name, t.image_url, t.created_at, t.updated_at " +
                "FROM toys t " +
                "LEFT JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.stock_quantity = 0 " +
                "ORDER BY t.toy_name";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                toys.add(extractToyFromResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error getting out of stock toys: " + e.getMessage());
            e.printStackTrace();
        }

        return toys;
    }

    /**
     * Updates the price of a toy and records it in price history.
     * ✅ NEW: Price modification with audit trail
     */
    public boolean updatePrice(int toyId, java.math.BigDecimal newPrice, int adminUserId) {
        String selectSql = "SELECT price FROM toys WHERE toy_id = ?";
        String updateSql = "UPDATE toys SET price = ? WHERE toy_id = ?";
        String historySql = "INSERT INTO price_history (toy_id, old_price, new_price, changed_by) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getInstance().getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            // Get old price
            java.math.BigDecimal oldPrice = null;
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setInt(1, toyId);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        oldPrice = rs.getBigDecimal("price");
                    }
                }
            }

            // Update toy price
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setBigDecimal(1, newPrice);
                updateStmt.setInt(2, toyId);
                int affectedRows = updateStmt.executeUpdate();
                if (affectedRows == 0) {
                    conn.rollback();
                    System.err.println("Price update failed: Toy not found (id=" + toyId + ")");
                    return false;
                }
            }

            // Record in price history
            try (PreparedStatement historyStmt = conn.prepareStatement(historySql)) {
                historyStmt.setInt(1, toyId);
                historyStmt.setBigDecimal(2, oldPrice);
                historyStmt.setBigDecimal(3, newPrice);
                historyStmt.setInt(4, adminUserId);
                historyStmt.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Price updated for toy id=" + toyId + " from " + oldPrice + " to " + newPrice);
            return true;

        } catch (SQLException e) {
            System.err.println("Error updating price: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Gets price history for a toy.
     * ✅ NEW: Retrieve audit trail of price changes
     */
    public List<java.util.Map<String, Object>> getPriceHistory(int toyId) {
        List<java.util.Map<String, Object>> history = new ArrayList<>();
        String sql = "SELECT price_history_id, old_price, new_price, changed_by, changed_at " +
                "FROM price_history WHERE toy_id = ? ORDER BY changed_at DESC LIMIT 10";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, toyId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> entry = new java.util.LinkedHashMap<>();
                    entry.put("price_history_id", rs.getInt("price_history_id"));
                    entry.put("old_price", rs.getBigDecimal("old_price"));
                    entry.put("new_price", rs.getBigDecimal("new_price"));
                    entry.put("changed_by", rs.getInt("changed_by"));
                    entry.put("changed_at", rs.getTimestamp("changed_at").toLocalDateTime());
                    history.add(entry);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting price history: " + e.getMessage());
            e.printStackTrace();
        }
        return history;
    }

    /**
     * Extracts toy from ResultSet.
     */
    /**
     * Helper method to extract Toy object from ResultSet.
     */
    private Toy extractToyFromResultSet(ResultSet rs) throws SQLException {
        Toy toy = new Toy();
        toy.setToyId(rs.getInt("toy_id"));
        toy.setToyName(rs.getString("toy_name"));
        toy.setDescription(rs.getString("description"));
        toy.setPrice(rs.getBigDecimal("price"));
        toy.setStockQuantity(rs.getInt("stock_quantity"));
        toy.setCategoryId(rs.getInt("category_id"));
        toy.setCategoryName(rs.getString("category_name"));
        toy.setImageUrl(rs.getString("image_url"));
        toy.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        toy.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return toy;
    }
}
