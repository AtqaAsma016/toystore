package com.example.wonderlandtoystore.models;

import java.math.BigDecimal;

/**
 * OrderItem model representing individual items in an order.
 */
public class OrderItem {
    private int orderItemId;
    private int orderId;
    private int toyId;
    private String toyName; // For display purposes
    private int quantity;
    private BigDecimal priceAtPurchase;
    private String imageUrl; // For display purposes

    // Constructors
    public OrderItem() {
    }

    public OrderItem(int orderItemId, int orderId, int toyId, String toyName,
                     int quantity, BigDecimal priceAtPurchase, String imageUrl) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.toyId = toyId;
        this.toyName = toyName;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
        this.imageUrl = imageUrl;
    }

    // Constructor for creating new order item
    public OrderItem(int orderId, int toyId, int quantity, BigDecimal priceAtPurchase) {
        this.orderId = orderId;
        this.toyId = toyId;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
    }

    // Getters and Setters
    public int getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getToyId() {
        return toyId;
    }

    public void setToyId(int toyId) {
        this.toyId = toyId;
    }

    public String getToyName() {
        return toyName;
    }

    public void setToyName(String toyName) {
        this.toyName = toyName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPriceAtPurchase() {
        return priceAtPurchase;
    }

    public void setPriceAtPurchase(BigDecimal priceAtPurchase) {
        this.priceAtPurchase = priceAtPurchase;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Calculated fields
    public BigDecimal getLineTotal() {
        return priceAtPurchase.multiply(BigDecimal.valueOf(quantity));
    }

    public String getFormattedPrice() {
        return String.format("PKR %,.2f", priceAtPurchase);  // Added comma separator
    }

    public String getFormattedLineTotal() {
        return String.format("PKR %,.2f", getLineTotal());  // Added comma separator
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "orderItemId=" + orderItemId +
                ", orderId=" + orderId +
                ", toyId=" + toyId +
                ", toyName='" + toyName + '\'' +
                ", quantity=" + quantity +
                ", priceAtPurchase=" + priceAtPurchase +
                ", lineTotal=" + getLineTotal() +
                '}';
    }
}