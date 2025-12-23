package com.example.wonderlandtoystore.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Model for sales report data.
 */
public class SalesReport {
    private LocalDate reportDate;
    private int totalOrders;
    private int deliveredOrders;
    private int pendingOrders;
    private BigDecimal totalRevenue;
    private BigDecimal averageOrderValue;
    private int totalItemsSold;
    private BigDecimal totalTax;
    private BigDecimal totalShipping;

    // Getters and Setters
    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public int getDeliveredOrders() { return deliveredOrders; }
    public void setDeliveredOrders(int deliveredOrders) { this.deliveredOrders = deliveredOrders; }

    public int getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(int pendingOrders) { this.pendingOrders = pendingOrders; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue; }

    public int getTotalItemsSold() { return totalItemsSold; }
    public void setTotalItemsSold(int totalItemsSold) { this.totalItemsSold = totalItemsSold; }

    public BigDecimal getTotalTax() { return totalTax; }
    public void setTotalTax(BigDecimal totalTax) { this.totalTax = totalTax; }

    public BigDecimal getTotalShipping() { return totalShipping; }
    public void setTotalShipping(BigDecimal totalShipping) { this.totalShipping = totalShipping; }

    // Formatted getters for UI display
    public String getFormattedRevenue() {
        return totalRevenue != null ? String.format("PKR %.2f", totalRevenue) : "PKR 0.00";
    }

    public String getFormattedAverageOrder() {
        return averageOrderValue != null ? String.format("PKR %.2f", averageOrderValue) : "PKR 0.00";
    }

    public String getFormattedTax() {
        return totalTax != null ? String.format("PKR %.2f", totalTax) : "PKR 0.00";
    }

    public String getFormattedShipping() {
        return totalShipping != null ? String.format("PKR %.2f", totalShipping) : "PKR 0.00";
    }

    public String getFormattedDate() {
        return reportDate != null ? reportDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "N/A";
    }
}

