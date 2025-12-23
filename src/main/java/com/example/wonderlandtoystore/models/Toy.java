package com.example.wonderlandtoystore.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Toy model representing products in the store.
 */
public class Toy {
    private int toyId;
    private String toyName;
    private String description;
    private BigDecimal price;
    private int stockQuantity;
    private int categoryId;
    private String categoryName; // For display purposes
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public Toy() {
    }

    public Toy(int toyId, String toyName, String description, BigDecimal price,
               int stockQuantity, int categoryId, String imageUrl,
               LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.toyId = toyId;
        this.toyName = toyName;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.categoryId = categoryId;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Constructor without IDs (for new toys)
    public Toy(String toyName, String description, BigDecimal price,
               int stockQuantity, int categoryId, String imageUrl) {
        this.toyName = toyName;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.categoryId = categoryId;
        this.imageUrl = imageUrl;
    }

    // Getters and Setters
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Utility methods
    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public boolean isLowStock(int threshold) {
        return stockQuantity > 0 && stockQuantity <= threshold;
    }

    public String getFormattedPrice() {
        return String.format("PKR %,.2f", price);  // Added comma separator
    }

    public String getStockStatus() {
        if (stockQuantity == 0) {
            return "Out of Stock";
        } else if (stockQuantity <= 5) {
            return "Low Stock (" + stockQuantity + " left)";
        } else {
            return "In Stock (" + stockQuantity + " available)";
        }
    }

    @Override
    public String toString() {
        return "Toy{" +
                "toyId=" + toyId +
                ", toyName='" + toyName + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", categoryId=" + categoryId +
                ", imageUrl='" + imageUrl + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Toy toy = (Toy) o;
        return toyId == toy.toyId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(toyId);
    }
}