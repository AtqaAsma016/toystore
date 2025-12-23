package com.example.wonderlandtoystore.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CartItem model representing items in a user's shopping cart.
 */
public class CartItem {
    private int cartId;
    private int userId;
    private int toyId;
    private String toyName;
    private BigDecimal price;
    private int quantity;
    private String imageUrl;
    private int stockQuantity; // Available stock for validation
    private LocalDateTime addedAt;

    // Constructors
    public CartItem() {
    }

    public CartItem(int cartId, int userId, int toyId, String toyName,
                    BigDecimal price, int quantity, String imageUrl,
                    int stockQuantity, LocalDateTime addedAt) {
        this.cartId = cartId;
        this.userId = userId;
        this.toyId = toyId;
        this.toyName = toyName;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.stockQuantity = stockQuantity;
        this.addedAt = addedAt;
    }

    // Constructor for adding to cart
    public CartItem(int userId, int toyId, int quantity) {
        this.userId = userId;
        this.toyId = toyId;
        this.quantity = quantity;
    }

    // Getters and Setters
    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    // Calculated fields
    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public String getFormattedPrice() {
        return String.format("PKR %,.2f", price);  // Added comma separator
    }

    public String getFormattedSubtotal() {
        return String.format("PKR %,.2f", getSubtotal());  // Added comma separator
    }

    public boolean canIncreaseQuantity() {
        return quantity < stockQuantity;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "cartId=" + cartId +
                ", userId=" + userId +
                ", toyId=" + toyId +
                ", toyName='" + toyName + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", subtotal=" + getSubtotal() +
                '}';
    }
}