package com.example.wonderlandtoystore.dao;

import com.example.wonderlandtoystore.models.ProductSalesReport;
import com.example.wonderlandtoystore.models.SalesReport;
import com.example.wonderlandtoystore.utils.Database;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Report operations.
 */
public class ReportDAO {

    /**
     * Gets sales report for a date range.
     */
    public SalesReport getSalesReportByDateRange(LocalDate startDate, LocalDate endDate) {
        SalesReport report = new SalesReport();
        report.setReportDate(LocalDate.now());

        String sql = "SELECT " +
                "COUNT(*) as total_orders, " +
                "SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) as delivered_orders, " +
                "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_orders, " +
                "COALESCE(SUM(total), 0) as total_revenue, " +
                "COALESCE(SUM(tax), 0) as total_tax, " +
                "COALESCE(SUM(shipping), 0) as total_shipping " +
                "FROM orders " +
                "WHERE DATE(created_at) BETWEEN ? AND ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, startDate.toString());
            stmt.setString(2, endDate.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    report.setTotalOrders(rs.getInt("total_orders"));
                    report.setDeliveredOrders(rs.getInt("delivered_orders"));
                    report.setPendingOrders(rs.getInt("pending_orders"));
                    report.setTotalRevenue(rs.getBigDecimal("total_revenue"));
                    report.setTotalTax(rs.getBigDecimal("total_tax"));
                    report.setTotalShipping(rs.getBigDecimal("total_shipping"));

                    // Calculate average order value
                    if (report.getTotalOrders() > 0) {
                        BigDecimal avg = report.getTotalRevenue()
                                .divide(new BigDecimal(report.getTotalOrders()), 2, BigDecimal.ROUND_HALF_UP);
                        report.setAverageOrderValue(avg);
                    } else {
                        report.setAverageOrderValue(BigDecimal.ZERO);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving sales report: " + e.getMessage());
            e.printStackTrace();
        }

        return report;
    }

    /**
     * Gets top selling products by date range.
     */
    public List<ProductSalesReport> getTopSellingProducts(LocalDate startDate, LocalDate endDate, int limit) {
        List<ProductSalesReport> products = new ArrayList<>();

        String sql = "SELECT " +
                "t.toy_id, " +
                "t.toy_name, " +
                "c.category_name, " +
                "SUM(oi.quantity) as quantity_sold, " +
                "SUM(oi.quantity * oi.price_at_purchase) as total_revenue, " +
                "t.price " +
                "FROM order_items oi " +
                "JOIN toys t ON oi.toy_id = t.toy_id " +
                "JOIN categories c ON t.category_id = c.category_id " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "WHERE DATE(o.created_at) BETWEEN ? AND ? " +
                "GROUP BY t.toy_id, t.toy_name, c.category_name, t.price " +
                "ORDER BY quantity_sold DESC " +
                "LIMIT ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, startDate.toString());
            stmt.setString(2, endDate.toString());
            stmt.setInt(3, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ProductSalesReport psr = new ProductSalesReport(
                            rs.getInt("toy_id"),
                            rs.getString("toy_name"),
                            rs.getString("category_name"),
                            rs.getInt("quantity_sold"),
                            rs.getBigDecimal("total_revenue"),
                            rs.getBigDecimal("price")
                    );
                    products.add(psr);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving top selling products: " + e.getMessage());
            e.printStackTrace();
        }

        return products;
    }

    /**
     * Gets sales by category for a date range.
     */
    public List<ProductSalesReport> getSalesByCategory(LocalDate startDate, LocalDate endDate) {
        List<ProductSalesReport> categories = new ArrayList<>();

        String sql = "SELECT " +
                "c.category_id as toy_id, " +
                "c.category_name as toy_name, " +
                "c.category_name, " +
                "SUM(oi.quantity) as quantity_sold, " +
                "SUM(oi.quantity * oi.price_at_purchase) as total_revenue " +
                "FROM order_items oi " +
                "JOIN toys t ON oi.toy_id = t.toy_id " +
                "JOIN categories c ON t.category_id = c.category_id " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "WHERE DATE(o.created_at) BETWEEN ? AND ? " +
                "GROUP BY c.category_id, c.category_name " +
                "ORDER BY total_revenue DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, startDate.toString());
            stmt.setString(2, endDate.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ProductSalesReport psr = new ProductSalesReport(
                            rs.getInt("toy_id"),
                            rs.getString("category_name"),
                            rs.getString("category_name"),
                            rs.getInt("quantity_sold"),
                            rs.getBigDecimal("total_revenue"),
                            BigDecimal.ZERO
                    );
                    categories.add(psr);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving sales by category: " + e.getMessage());
            e.printStackTrace();
        }

        return categories;
    }

    /**
     * Gets monthly sales trends for the last 12 months.
     */
    public List<SalesReport> getMonthlySalesTrends() {
        List<SalesReport> trends = new ArrayList<>();

        String sql = "SELECT " +
                "DATE_FORMAT(o.created_at, '%Y-%m-01') as report_date, " +
                "COUNT(*) as total_orders, " +
                "SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) as delivered_orders, " +
                "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_orders, " +
                "COALESCE(SUM(o.total), 0) as total_revenue, " +
                "COALESCE(SUM(o.tax), 0) as total_tax, " +
                "COALESCE(SUM(o.shipping), 0) as total_shipping " +
                "FROM orders o " +
                "WHERE o.created_at >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH) " +
                "GROUP BY DATE_FORMAT(o.created_at, '%Y-%m-01') " +
                "ORDER BY report_date DESC";

        try (Connection conn = Database.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SalesReport report = new SalesReport();
                report.setReportDate(rs.getDate("report_date").toLocalDate());
                report.setTotalOrders(rs.getInt("total_orders"));
                report.setDeliveredOrders(rs.getInt("delivered_orders"));
                report.setPendingOrders(rs.getInt("pending_orders"));
                report.setTotalRevenue(rs.getBigDecimal("total_revenue"));
                report.setTotalTax(rs.getBigDecimal("total_tax"));
                report.setTotalShipping(rs.getBigDecimal("total_shipping"));

                if (report.getTotalOrders() > 0) {
                    BigDecimal avg = report.getTotalRevenue()
                            .divide(new BigDecimal(report.getTotalOrders()), 2, BigDecimal.ROUND_HALF_UP);
                    report.setAverageOrderValue(avg);
                } else {
                    report.setAverageOrderValue(BigDecimal.ZERO);
                }

                trends.add(report);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error retrieving monthly sales trends: " + e.getMessage());
            e.printStackTrace();
        }

        return trends;
    }
}

