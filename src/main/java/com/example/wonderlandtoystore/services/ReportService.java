package com.example.wonderlandtoystore.services;

import com.example.wonderlandtoystore.dao.ReportDAO;
import com.example.wonderlandtoystore.models.ProductSalesReport;
import com.example.wonderlandtoystore.models.SalesReport;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Service layer for report operations.
 */
public class ReportService {
    private final ReportDAO reportDAO;

    public ReportService() {
        this.reportDAO = new ReportDAO();
    }

    /**
     * Gets sales report for a date range.
     */
    public SalesReport generateSalesReport(LocalDate startDate, LocalDate endDate) {
        System.out.println("📊 Generating sales report from " + startDate + " to " + endDate);
        return reportDAO.getSalesReportByDateRange(startDate, endDate);
    }

    /**
     * Gets sales report for the current month.
     */
    public SalesReport generateMonthlyReport() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());

        System.out.println("📊 Generating monthly report for " + YearMonth.from(today));
        return generateSalesReport(firstDay, lastDay);
    }

    /**
     * Gets sales report for the current year.
     */
    public SalesReport generateYearlyReport() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfYear(1);
        LocalDate lastDay = today.withDayOfYear(today.lengthOfYear());

        System.out.println("📊 Generating yearly report for " + today.getYear());
        return generateSalesReport(firstDay, lastDay);
    }

    /**
     * Gets sales report for the last 7 days.
     */
    public SalesReport generateWeeklyReport() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);

        System.out.println("📊 Generating weekly report");
        return generateSalesReport(weekAgo, today);
    }

    /**
     * Gets sales report for the last 30 days.
     */
    public SalesReport generateLast30DaysReport() {
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysAgo = today.minusDays(30);

        System.out.println("📊 Generating last 30 days report");
        return generateSalesReport(thirtyDaysAgo, today);
    }

    /**
     * Gets top selling products for a date range.
     */
    public List<ProductSalesReport> getTopSellingProducts(LocalDate startDate, LocalDate endDate) {
        System.out.println("📊 Retrieving top 10 selling products from " + startDate + " to " + endDate);
        return reportDAO.getTopSellingProducts(startDate, endDate, 10);
    }

    /**
     * Gets top selling products for the current month.
     */
    public List<ProductSalesReport> getTopSellingProductsThisMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());

        System.out.println("📊 Retrieving top 10 selling products this month");
        return getTopSellingProducts(firstDay, lastDay);
    }

    /**
     * Gets sales breakdown by category.
     */
    public List<ProductSalesReport> getSalesByCategory(LocalDate startDate, LocalDate endDate) {
        System.out.println("📊 Retrieving sales by category from " + startDate + " to " + endDate);
        return reportDAO.getSalesByCategory(startDate, endDate);
    }

    /**
     * Gets monthly sales trends for the last 12 months.
     */
    public List<SalesReport> getMonthlySalesTrends() {
        System.out.println("📊 Retrieving monthly sales trends (last 12 months)");
        return reportDAO.getMonthlySalesTrends();
    }

    /**
     * Gets sales by category for the current month.
     */
    public List<ProductSalesReport> getSalesByCategoryThisMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());

        System.out.println("📊 Retrieving sales by category this month");
        return getSalesByCategory(firstDay, lastDay);
    }
}

