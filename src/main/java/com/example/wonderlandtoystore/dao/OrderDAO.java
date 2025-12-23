package com.example.wonderlandtoystore.dao;

import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.Order.OrderStatus;
import com.example.wonderlandtoystore.models.OrderItem;
import com.example.wonderlandtoystore.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Order operations.
 */
public class OrderDAO {

    /**
     * Creates a new order with order items atomically.
     *
     * @param order the Order object
     * @param orderItems list of OrderItem objects
     * @return the generated order ID, or -1 if creation failed
     */
    public int createOrder(Order order, List<OrderItem> orderItems) {
        String orderSql = "INSERT INTO orders (user_id, subtotal, tax, shipping, total, status, shipping_address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String orderItemSql = "INSERT INTO order_items (order_id, toy_id, quantity, price_at_purchase) " +
                "VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = Database.getInstance().getConnection();
            conn.setAutoCommit(false); // Start transaction

            int orderId = -1;

            // Insert order
            try (PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setInt(1, order.getUserId());
                orderStmt.setBigDecimal(2, order.getSubtotal());
                orderStmt.setBigDecimal(3, order.getTax());
                orderStmt.setBigDecimal(4, order.getShipping());
                orderStmt.setBigDecimal(5, order.getTotal());
                orderStmt.setString(6, order.getStatus().name());
                orderStmt.setString(7, order.getShippingAddress());

                int affectedRows = orderStmt.executeUpdate();

                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = orderStmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            orderId = generatedKeys.getInt(1);
                            order.setOrderId(orderId);
                        }
                    }
                }
            }

            if (orderId == -1) {
                conn.rollback();
                return -1;
            }

            // Insert order items
            try (PreparedStatement itemStmt = conn.prepareStatement(orderItemSql)) {
                for (OrderItem item : orderItems) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getToyId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setBigDecimal(4, item.getPriceAtPurchase());
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            conn.commit(); // Commit transaction
            System.out.println("Order created successfully with ID: " + orderId);
            return orderId;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error rolling back transaction: " + ex.getMessage());
                }
            }
            System.err.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
        return -1;
    }

    /**
     * Gets all orders for a specific user.
     *
     * @param userId the user ID
     * @return List of orders
     */
    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT order_id, user_id, order_date, subtotal, tax, shipping, " +
                "total, status, shipping_address " +
                "FROM orders " +
                "WHERE user_id = ? " +
                "ORDER BY order_date DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = extractOrderFromResultSet(rs);
                    order.setOrderItems(getOrderItems(order.getOrderId()));
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting orders by user: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * Gets all orders (admin function).
     *
     * @return List of all orders
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT order_id, user_id, order_date, subtotal, tax, shipping, " +
                "total, status, shipping_address " +
                "FROM orders " +
                "ORDER BY order_date DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Order order = extractOrderFromResultSet(rs);
                order.setOrderItems(getOrderItems(order.getOrderId()));
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all orders: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * Gets a specific order by ID.
     *
     * @param orderId the order ID
     * @return Order object if found, null otherwise
     */
    public Order getOrderById(int orderId) {
        String sql = "SELECT order_id, user_id, order_date, subtotal, tax, shipping, " +
                "total, status, shipping_address " +
                "FROM orders " +
                "WHERE order_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Order order = extractOrderFromResultSet(rs);
                    order.setOrderItems(getOrderItems(orderId));
                    return order;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting order by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Gets order items for a specific order.
     *
     * @param orderId the order ID
     * @return List of order items
     */
    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.toy_id, t.toy_name, " +
                "oi.quantity, oi.price_at_purchase, t.image_url " +
                "FROM order_items oi " +
                "JOIN toys t ON oi.toy_id = t.toy_id " +
                "WHERE oi.order_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(extractOrderItemFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting order items: " + e.getMessage());
            e.printStackTrace();
        }
        return items;
    }

    /**
     * Updates order status.
     *
     * @param orderId the order ID
     * @param status  the new order status
     * @return true if update was successful, false otherwise
     */
    public boolean updateOrderStatus(int orderId, OrderStatus status) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, orderId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets orders by status.
     *
     * @param status the order status to filter by
     * @return List of orders with the specified status
     */
    public List<Order> getOrdersByStatus(OrderStatus status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT order_id, user_id, order_date, subtotal, tax, shipping, " +
                "total, status, shipping_address " +
                "FROM orders " +
                "WHERE status = ? " +
                "ORDER BY order_date DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = extractOrderFromResultSet(rs);
                    order.setOrderItems(getOrderItems(order.getOrderId()));
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting orders by status: " + e.getMessage());
            e.printStackTrace();
        }
        return orders;
    }

    /**
     * Helper method to extract Order object from ResultSet.
     */
    private Order extractOrderFromResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderDate(rs.getTimestamp("order_date").toLocalDateTime());
        order.setSubtotal(rs.getBigDecimal("subtotal"));
        order.setTax(rs.getBigDecimal("tax"));
        order.setShipping(rs.getBigDecimal("shipping"));
        order.setTotal(rs.getBigDecimal("total"));
        order.setStatus(OrderStatus.valueOf(rs.getString("status")));
        order.setShippingAddress(rs.getString("shipping_address"));
        return order;
    }

    /**
     * Helper method to extract OrderItem object from ResultSet.
     */
    private OrderItem extractOrderItemFromResultSet(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setOrderItemId(rs.getInt("order_item_id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setToyId(rs.getInt("toy_id"));
        item.setToyName(rs.getString("toy_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPriceAtPurchase(rs.getBigDecimal("price_at_purchase"));
        item.setImageUrl(rs.getString("image_url"));
        return item;
    }
}
