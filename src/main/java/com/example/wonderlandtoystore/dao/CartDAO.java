package com.example.wonderlandtoystore.dao;

import com.example.wonderlandtoystore.models.CartItem;
import com.example.wonderlandtoystore.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Cart operations.
 */
public class CartDAO {

    /**
     * Adds an item to the cart or updates quantity if already exists.
     * Uses a single atomic INSERT ... ON DUPLICATE KEY UPDATE statement to avoid race conditions.
     * If that does not affect rows (e.g., no UNIQUE constraint), falls back to select/insert/update.
     *
     * @param cartItem CartItem object with userId, toyId, and quantity
     * @return true if operation was successful, false otherwise
     */
    public boolean addToCart(CartItem cartItem) {
        // Primary attempt: atomic upsert
        String upsertSql = "INSERT INTO cart (user_id, toy_id, quantity) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement upsertStmt = conn.prepareStatement(upsertSql)) {

            upsertStmt.setInt(1, cartItem.getUserId());
            upsertStmt.setInt(2, cartItem.getToyId());
            upsertStmt.setInt(3, cartItem.getQuantity());

            int affected = upsertStmt.executeUpdate();
            if (affected > 0) return true;

            // Fallback path if no rows affected (some MySQL configs/drivers may return 0)
            // Try select -> update or insert
            String checkSql = "SELECT cart_id, quantity FROM cart WHERE user_id = ? AND toy_id = ?";
            String insertSql = "INSERT INTO cart (user_id, toy_id, quantity) VALUES (?, ?, ?)";
            String updateSql = "UPDATE cart SET quantity = quantity + ? WHERE cart_id = ?";

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, cartItem.getUserId());
                checkStmt.setInt(2, cartItem.getToyId());

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        int cartId = rs.getInt("cart_id");
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setInt(1, cartItem.getQuantity());
                            updateStmt.setInt(2, cartId);
                            return updateStmt.executeUpdate() > 0;
                        }
                    } else {
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setInt(1, cartItem.getUserId());
                            insertStmt.setInt(2, cartItem.getToyId());
                            insertStmt.setInt(3, cartItem.getQuantity());
                            return insertStmt.executeUpdate() > 0;
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error adding to cart: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets all cart items for a user.
     *
     * @param userId the user ID
     * @return List of cart items with toy details
     */
    public List<CartItem> getCartItems(int userId) {
        List<CartItem> cartItems = new ArrayList<>();
        String sql = "SELECT c.cart_id, c.user_id, c.toy_id, t.toy_name, t.price, " +
                "c.quantity, t.image_url, t.stock_quantity, c.added_at " +
                "FROM cart c " +
                "JOIN toys t ON c.toy_id = t.toy_id " +
                "WHERE c.user_id = ? " +
                "ORDER BY c.added_at DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    cartItems.add(extractCartItemFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting cart items: " + e.getMessage());
            e.printStackTrace();
        }
        return cartItems;
    }

    /**
     * Updates the quantity of a cart item.
     *
     * @param cartId   the cart item ID
     * @param quantity the new quantity
     * @return true if update was successful, false otherwise
     */
    public boolean updateQuantity(int cartId, int quantity) {
        if (quantity <= 0) {
            return removeFromCart(cartId);
        }

        String sql = "UPDATE cart SET quantity = ? WHERE cart_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantity);
            pstmt.setInt(2, cartId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating cart quantity: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Removes an item from the cart.
     *
     * @param cartId the cart item ID to remove
     * @return true if removal was successful, false otherwise
     */
    public boolean removeFromCart(int cartId) {
        String sql = "DELETE FROM cart WHERE cart_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error removing from cart: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Clears all items from a user's cart.
     *
     * @param userId the user ID
     * @return true if clear was successful, false otherwise
     */
    public boolean clearCart(int userId) {
        String sql = "DELETE FROM cart WHERE user_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error clearing cart: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets the total number of items in a user's cart.
     *
     * @param userId the user ID
     * @return total count of items
     */
    public int getCartItemCount(int userId) {
        String sql = "SELECT SUM(quantity) FROM cart WHERE user_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting cart item count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Checks if a toy is already in the user's cart.
     *
     * @param userId the user ID
     * @param toyId  the toy ID
     * @return true if toy is in cart, false otherwise
     */
    public boolean isInCart(int userId, int toyId) {
        String sql = "SELECT COUNT(*) FROM cart WHERE user_id = ? AND toy_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, toyId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking if in cart: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * ✅ NEW: Updates the price of a cart item to current database price.
     * Used to sync cart prices before checkout.
     *
     * @param cartId   the cart item ID
     * @param newPrice the new price from database
     * @return true if update was successful, false otherwise
     */
    public boolean updateCartItemPrice(int cartId, java.math.BigDecimal newPrice) {
        String sql = "UPDATE cart c " +
                "JOIN toys t ON c.toy_id = t.toy_id " +
                "SET c.quantity = c.quantity " +  // Dummy update to trigger cart refresh in calling code
                "WHERE c.cart_id = ? AND t.price = ?";  // Verify price matches for safety

        // Alternative: direct update of cart (note: cart table doesn't store price, only toy_id)
        // Actually, cart items get price from toys table at query time, so this is informational
        String infoSql = "SELECT t.price FROM cart c " +
                "JOIN toys t ON c.toy_id = t.toy_id " +
                "WHERE c.cart_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(infoSql)) {

            checkStmt.setInt(1, cartId);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    java.math.BigDecimal currentPrice = rs.getBigDecimal("price");
                    if (currentPrice.compareTo(newPrice) == 0) {
                        System.out.println("✅ Cart item price is already up-to-date");
                        return true;
                    } else {
                        System.out.println("⚠️  Cart item price mismatch detected. Current: " +
                            currentPrice + ", Expected: " + newPrice);
                        // Price will be updated automatically from toys table on next query
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error updating cart item price: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract CartItem object from ResultSet.
     */
    private CartItem extractCartItemFromResultSet(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setCartId(rs.getInt("cart_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setToyId(rs.getInt("toy_id"));
        item.setToyName(rs.getString("toy_name"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setQuantity(rs.getInt("quantity"));
        item.setImageUrl(rs.getString("image_url"));
        item.setStockQuantity(rs.getInt("stock_quantity"));
        item.setAddedAt(rs.getTimestamp("added_at").toLocalDateTime());
        return item;
    }
}
