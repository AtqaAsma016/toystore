package com.example.wonderlandtoystore.models;

import java.math.BigDecimal;

/**
 * Model for product sales statistics in reports.
 */
public class ProductSalesReport {
    private int toyId;
    private String toyName;
    private String categoryName;
    private int quantitySold;
    private BigDecimal totalRevenue;
    private BigDecimal price;

    // Constructors
    public ProductSalesReport() {
    }

    public ProductSalesReport(int toyId, String toyName, String categoryName,
                             int quantitySold, BigDecimal totalRevenue, BigDecimal price) {
        this.toyId = toyId;
        this.toyName = toyName;
        this.categoryName = categoryName;
        this.quantitySold = quantitySold;
        this.totalRevenue = totalRevenue;
        this.price = price;
    }

    // Getters and Setters
    public int getToyId() { return toyId; }
    public void setToyId(int toyId) { this.toyId = toyId; }

    public String getToyName() { return toyName; }
    public void setToyName(String toyName) { this.toyName = toyName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public int getQuantitySold() { return quantitySold; }
    public void setQuantitySold(int quantitySold) { this.quantitySold = quantitySold; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    // Formatted getters
    public String getFormattedRevenue() {
        return totalRevenue != null ? String.format("PKR %.2f", totalRevenue) : "PKR 0.00";
    }

    public String getFormattedPrice() {
        return price != null ? String.format("PKR %.2f", price) : "PKR 0.00";
    }
}

