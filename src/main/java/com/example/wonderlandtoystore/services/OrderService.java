package com.example.wonderlandtoystore.services;

import com.example.wonderlandtoystore.dao.CartDAO;
import com.example.wonderlandtoystore.dao.OrderDAO;
import com.example.wonderlandtoystore.dao.ToyDAO;
import com.example.wonderlandtoystore.models.CartItem;
import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.Order.OrderStatus;
import com.example.wonderlandtoystore.models.OrderItem;
import com.example.wonderlandtoystore.utils.Database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for order operations with UPDATED PRICING calculations.
 *
 * CRITICAL: These constants MUST match CartService exactly!
 */
public class OrderService {
    private final OrderDAO orderDAO;
    private final CartDAO cartDAO;
    private final ToyDAO toyDAO;
    private final CartService cartService;

    // ✅ UPDATED PRICING CONSTANTS (Must match CartService!)
    private static final BigDecimal TAX_RATE = new BigDecimal("0.075"); // 7.5% GST
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("10000.00"); // PKR 10,000
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("250.00"); // PKR 250

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.cartDAO = new CartDAO();
        this.toyDAO = new ToyDAO();
        this.cartService = new CartService();
    }

    /**
     * Places an order from the user's cart with UPDATED pricing.
     */
    public Order placeOrder(int userId, String shippingAddress) {
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            System.err.println("Order failed: Shipping address is required");
            return null;
        }

        // Validate cart
        CartService.ValidationResult validation = cartService.validateCart(userId);
        if (!validation.isValid()) {
            System.err.println("Order failed: " + validation.getMessage());
            return null;
        }

        // Get cart items
        List<CartItem> cartItems = cartDAO.getCartItems(userId);
        if (cartItems.isEmpty()) {
            System.err.println("Order failed: Cart is empty");
            return null;
        }

        // Calculate totals using CartService (ensures consistency)
        CartService.CartSummary summary = cartService.getCartSummary(userId);

        // Create order
        Order order = new Order(
                userId,
                summary.getSubtotal(),
                summary.getTax(),
                summary.getShipping(),
                summary.getTotal(),
                shippingAddress.trim()
        );

        // Create order items from cart items
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(
                    0, // orderId will be set after order creation
                    cartItem.getToyId(),
                    cartItem.getQuantity(),
                    cartItem.getPrice()
            );
            orderItems.add(orderItem);
        }

        // Create order in database (atomic operation)
        int orderId = orderDAO.createOrder(order, orderItems);
        if (orderId <= 0) {
            System.err.println("Order failed: Could not create order");
            return null;
        }

        // Decrement stock for each item
        boolean stockUpdateSuccess = true;
        for (CartItem item : cartItems) {
            if (!toyDAO.decrementStock(item.getToyId(), item.getQuantity())) {
                System.err.println("Warning: Failed to decrement stock for toy ID: " + item.getToyId());
                stockUpdateSuccess = false;
            }
        }

        if (!stockUpdateSuccess) {
            System.err.println("Warning: Some stock quantities may not have been updated");
        }

        // Clear cart after successful order
        cartDAO.clearCart(userId);

        // Return the complete order
        System.out.println("✅ Order #" + orderId + " placed successfully - Total: PKR " + summary.getTotal());
        return orderDAO.getOrderById(orderId);
    }

    public List<Order> getUserOrders(int userId) {
        return orderDAO.getOrdersByUser(userId);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    public Order getOrderById(int orderId) {
        return orderDAO.getOrderById(orderId);
    }

    public boolean updateOrderStatus(int orderId, OrderStatus status) {
        return orderDAO.updateOrderStatus(orderId, status);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderDAO.getOrdersByStatus(status);
    }

    /**
     * Calculates total revenue from all delivered orders.
     */
    public BigDecimal calculateTotalRevenue() {
        List<Order> deliveredOrders = orderDAO.getOrdersByStatus(OrderStatus.DELIVERED);
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Order order : deliveredOrders) {
            totalRevenue = totalRevenue.add(order.getTotal());
        }

        return totalRevenue;
    }

    /**
     * Gets order statistics with UPDATED formatting.
     */
    public OrderStatistics getOrderStatistics() {
        List<Order> allOrders = orderDAO.getAllOrders();

        int totalOrders = allOrders.size();
        int pendingOrders = 0;
        int processingOrders = 0;
        int shippedOrders = 0;
        int deliveredOrders = 0;
        int cancelledOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Order order : allOrders) {
            switch (order.getStatus()) {
                case PENDING -> pendingOrders++;
                case PROCESSING -> processingOrders++;
                case SHIPPED -> shippedOrders++;
                case DELIVERED -> {
                    deliveredOrders++;
                    totalRevenue = totalRevenue.add(order.getTotal());
                }
                case CANCELLED -> cancelledOrders++;
            }
        }

        return new OrderStatistics(
                totalOrders,
                pendingOrders,
                processingOrders,
                shippedOrders,
                deliveredOrders,
                cancelledOrders,
                totalRevenue
        );
    }

    /**
     * Gets the total amount spent by a user on delivered orders.
     */
    public double getUserTotalSpent(int userId) {
        String sql = "SELECT COALESCE(SUM(total), 0) as total_spent " +
                "FROM orders " +
                "WHERE user_id = ? AND status = 'DELIVERED'";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_spent");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting user total spent: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Inner class for order statistics with UPDATED formatting.
     */
    public static class OrderStatistics {
        private final int totalOrders;
        private final int pendingOrders;
        private final int processingOrders;
        private final int shippedOrders;
        private final int deliveredOrders;
        private final int cancelledOrders;
        private final BigDecimal totalRevenue;

        public OrderStatistics(int totalOrders, int pendingOrders, int processingOrders,
                               int shippedOrders, int deliveredOrders, int cancelledOrders,
                               BigDecimal totalRevenue) {
            this.totalOrders = totalOrders;
            this.pendingOrders = pendingOrders;
            this.processingOrders = processingOrders;
            this.shippedOrders = shippedOrders;
            this.deliveredOrders = deliveredOrders;
            this.cancelledOrders = cancelledOrders;
            this.totalRevenue = totalRevenue;
        }

        public int getTotalOrders() { return totalOrders; }
        public int getPendingOrders() { return pendingOrders; }
        public int getProcessingOrders() { return processingOrders; }
        public int getShippedOrders() { return shippedOrders; }
        public int getDeliveredOrders() { return deliveredOrders; }
        public int getCancelledOrders() { return cancelledOrders; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }

        // ✅ UPDATED FORMATTING with comma separators
        public String getFormattedRevenue() { return String.format("PKR %,.2f", totalRevenue); }
    }
}