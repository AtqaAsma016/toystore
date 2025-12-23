package com.example.wonderlandtoystore.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Order model representing a customer's order with UPDATED pricing display.
 */
public class Order {
    private int orderId;
    private int userId;
    private LocalDateTime orderDate;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal shipping;
    private BigDecimal total;
    private OrderStatus status;
    private String shippingAddress;
    private List<OrderItem> orderItems;

    public enum OrderStatus {
        PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }

    // Constructors
    public Order() {
        this.orderItems = new ArrayList<>();
    }

    public Order(int orderId, int userId, LocalDateTime orderDate,
                 BigDecimal subtotal, BigDecimal tax, BigDecimal shipping,
                 BigDecimal total, OrderStatus status, String shippingAddress) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderDate = orderDate;
        this.subtotal = subtotal;
        this.tax = tax;
        this.shipping = shipping;
        this.total = total;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.orderItems = new ArrayList<>();
    }

    public Order(int userId, BigDecimal subtotal, BigDecimal tax,
                 BigDecimal shipping, BigDecimal total, String shippingAddress) {
        this.userId = userId;
        this.subtotal = subtotal;
        this.tax = tax;
        this.shipping = shipping;
        this.total = total;
        this.shippingAddress = shippingAddress;
        this.status = OrderStatus.PENDING;
        this.orderItems = new ArrayList<>();
    }

    // Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }

    public BigDecimal getShipping() { return shipping; }
    public void setShipping(BigDecimal shipping) { this.shipping = shipping; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }

    public void addOrderItem(OrderItem item) { this.orderItems.add(item); }

    // ✅ UPDATED Utility methods with comma separators
    public String getFormattedOrderDate() {
        if (orderDate == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        return orderDate.format(formatter);
    }

    public String getFormattedSubtotal() {
        return String.format("PKR %,.2f", subtotal);
    }

    public String getFormattedTax() {
        return String.format("PKR %,.2f", tax);
    }

    public String getFormattedShipping() {
        if (shipping.compareTo(BigDecimal.ZERO) == 0) {
            return "FREE";
        }
        return String.format("PKR %,.2f", shipping);
    }

    public String getFormattedTotal() {
        return String.format("PKR %,.2f", total);
    }

    public int getTotalItems() {
        return orderItems.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", userId=" + userId +
                ", orderDate=" + orderDate +
                ", total=" + total +
                ", status=" + status +
                ", items=" + orderItems.size() +
                '}';
    }
}