package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.ProductSalesReport;
import com.example.wonderlandtoystore.models.SalesReport;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.ReportService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller for the admin reports page.
 */
public class AdminReportsController {

    @FXML private Label adminLabel;

    // Sales Summary Tab
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label summaryTotalOrdersLabel;
    @FXML private Label summaryTotalRevenueLabel;
    @FXML private Label summaryAvgOrderLabel;
    @FXML private Label summaryDeliveredLabel;
    @FXML private Label summaryPendingLabel;
    @FXML private Label summaryTaxLabel;
    @FXML private Label summaryShippingLabel;

    // Top Products Tab
    @FXML private DatePicker topProductsStartDate;
    @FXML private DatePicker topProductsEndDate;
    @FXML private TableView<ProductSalesReport> topProductsTable;
    @FXML private TableColumn<ProductSalesReport, String> productRankColumn;
    @FXML private TableColumn<ProductSalesReport, String> productNameColumn;
    @FXML private TableColumn<ProductSalesReport, String> productCategoryColumn;
    @FXML private TableColumn<ProductSalesReport, String> productQtyColumn;
    @FXML private TableColumn<ProductSalesReport, String> productRevenueColumn;
    @FXML private Label topProductsResultLabel;

    // Category Sales Tab
    @FXML private DatePicker categoryStartDate;
    @FXML private DatePicker categoryEndDate;
    @FXML private TableView<ProductSalesReport> categorySalesTable;
    @FXML private TableColumn<ProductSalesReport, String> categoryNameColumn;
    @FXML private TableColumn<ProductSalesReport, String> categoryQtyColumn;
    @FXML private TableColumn<ProductSalesReport, String> categoryRevenueColumn;
    @FXML private Label categoryResultLabel;

    // Monthly Trends Tab
    @FXML private TableView<SalesReport> monthlyTrendsTable;
    @FXML private TableColumn<SalesReport, String> monthColumn;
    @FXML private TableColumn<SalesReport, String> trendsOrdersColumn;
    @FXML private TableColumn<SalesReport, String> trendsDeliveredColumn;
    @FXML private TableColumn<SalesReport, String> trendsPendingColumn;
    @FXML private TableColumn<SalesReport, String> trendsRevenueColumn;
    @FXML private TableColumn<SalesReport, String> trendsAvgColumn;
    @FXML private Label trendsResultLabel;

    private final ReportService reportService;
    private User currentAdmin;

    // Store current reports for export
    private SalesReport currentSalesReport;
    private List<ProductSalesReport> currentTopProducts;
    private List<ProductSalesReport> currentCategoryReport;
    private List<SalesReport> currentMonthlyTrends;

    public AdminReportsController() {
        this.reportService = new ReportService();
    }

    @FXML
    private void initialize() {
        currentAdmin = SceneManager.getInstance().getCurrentUser();

        if (currentAdmin != null && currentAdmin.isAdmin()) {
            adminLabel.setText(currentAdmin.getFullName());
            setupTables();
            initializeDatePickers();
        } else {
            showAlert("Unauthorized access", Alert.AlertType.ERROR);
            SceneManager.getInstance().logout();
        }
    }

    // ==================== TABLE SETUP ====================

    private void setupTables() {
        // Top Products Table
        productRankColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(topProductsTable.getItems().indexOf(cellData.getValue()) + 1)));

        productNameColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getToyName()));

        productCategoryColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getCategoryName()));

        productQtyColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(cellData.getValue().getQuantitySold())));

        productRevenueColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFormattedRevenue()));

        // Category Sales Table
        categoryNameColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getCategoryName()));

        categoryQtyColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(cellData.getValue().getQuantitySold())));

        categoryRevenueColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFormattedRevenue()));

        // Monthly Trends Table
        monthColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFormattedDate()));

        trendsOrdersColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(cellData.getValue().getTotalOrders())));

        trendsDeliveredColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(cellData.getValue().getDeliveredOrders())));

        trendsPendingColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(cellData.getValue().getPendingOrders())));

        trendsRevenueColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFormattedRevenue()));

        trendsAvgColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getFormattedAverageOrder()));
    }

    // ==================== DATE PICKER SETUP ====================

    private void initializeDatePickers() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);

        // Sales Summary Tab
        startDatePicker.setValue(firstDay);
        endDatePicker.setValue(today);

        // Top Products Tab
        topProductsStartDate.setValue(firstDay);
        topProductsEndDate.setValue(today);

        // Category Sales Tab
        categoryStartDate.setValue(firstDay);
        categoryEndDate.setValue(today);
    }

    // ==================== SALES SUMMARY TAB ====================

    @FXML
    private void handleThisMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        startDatePicker.setValue(firstDay);
        endDatePicker.setValue(today);
        handleGenerateReport();
    }

    @FXML
    private void handleLast30Days() {
        LocalDate today = LocalDate.now();
        startDatePicker.setValue(today.minusDays(30));
        endDatePicker.setValue(today);
        handleGenerateReport();
    }

    @FXML
    private void handleThisYear() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfYear(1);
        startDatePicker.setValue(firstDay);
        endDatePicker.setValue(today);
        handleGenerateReport();
    }

    @FXML
    private void handleQuickReports() {
        // This is just for UI feedback
    }

    @FXML
    private void handleGenerateReport() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            showAlert("Please select date range", Alert.AlertType.WARNING);
            return;
        }

        if (startDate.isAfter(endDate)) {
            showAlert("Start date must be before end date", Alert.AlertType.WARNING);
            return;
        }

        try {
            currentSalesReport = reportService.generateSalesReport(startDate, endDate);
            updateSummaryDisplay();
        } catch (Exception e) {
            System.err.println("❌ Error generating report: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error generating report", Alert.AlertType.ERROR);
        }
    }

    private void updateSummaryDisplay() {
        if (currentSalesReport == null) return;

        summaryTotalOrdersLabel.setText(String.valueOf(currentSalesReport.getTotalOrders()));
        summaryTotalRevenueLabel.setText(currentSalesReport.getFormattedRevenue());
        summaryAvgOrderLabel.setText(currentSalesReport.getFormattedAverageOrder());
        summaryDeliveredLabel.setText(String.valueOf(currentSalesReport.getDeliveredOrders()));
        summaryPendingLabel.setText(String.valueOf(currentSalesReport.getPendingOrders()));
        summaryTaxLabel.setText(currentSalesReport.getFormattedTax());
        summaryShippingLabel.setText(currentSalesReport.getFormattedShipping());
    }

    @FXML
    private void handleExportCSV() {
        if (currentSalesReport == null) {
            showAlert("Please generate a report first", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save CSV Report");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName("sales_report_" + LocalDate.now() + ".csv");

        File file = fileChooser.showSaveDialog(SceneManager.getInstance().getPrimaryStage());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Sales Report - " + LocalDate.now());
                writer.println("Total Orders," + currentSalesReport.getTotalOrders());
                writer.println("Delivered Orders," + currentSalesReport.getDeliveredOrders());
                writer.println("Pending Orders," + currentSalesReport.getPendingOrders());
                writer.println("Total Revenue," + currentSalesReport.getTotalRevenue());
                writer.println("Total Tax," + currentSalesReport.getTotalTax());
                writer.println("Total Shipping," + currentSalesReport.getTotalShipping());
                writer.println("Average Order Value," + currentSalesReport.getAverageOrderValue());

                showAlert("Report exported successfully", Alert.AlertType.INFORMATION);
                System.out.println("✅ CSV report exported to: " + file.getAbsolutePath());
            } catch (IOException e) {
                showAlert("Error exporting CSV", Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleExportPDF() {
        showAlert("PDF export will be available in the next update", Alert.AlertType.INFORMATION);
    }

    // ==================== TOP PRODUCTS TAB ====================

    @FXML
    private void handleLoadTopProducts() {
        LocalDate startDate = topProductsStartDate.getValue();
        LocalDate endDate = topProductsEndDate.getValue();

        if (startDate == null || endDate == null) {
            showAlert("Please select date range", Alert.AlertType.WARNING);
            return;
        }

        if (startDate.isAfter(endDate)) {
            showAlert("Start date must be before end date", Alert.AlertType.WARNING);
            return;
        }

        try {
            currentTopProducts = reportService.getTopSellingProducts(startDate, endDate);
            ObservableList<ProductSalesReport> data = FXCollections.observableArrayList(currentTopProducts);
            topProductsTable.setItems(data);

            topProductsResultLabel.setText("Showing " + currentTopProducts.size() + " top selling products");
        } catch (Exception e) {
            System.err.println("❌ Error loading top products: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error loading report", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleExportTopProductsCSV() {
        if (currentTopProducts == null || currentTopProducts.isEmpty()) {
            showAlert("Please load top products report first", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Products CSV Report");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName("top_products_" + LocalDate.now() + ".csv");

        File file = fileChooser.showSaveDialog(SceneManager.getInstance().getPrimaryStage());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Top Selling Products Report - " + LocalDate.now());
                writer.println("Rank,Product Name,Category,Quantity Sold,Total Revenue");

                int rank = 1;
                for (ProductSalesReport product : currentTopProducts) {
                    writer.printf("%d,%s,%s,%d,%s%n",
                            rank++,
                            product.getToyName(),
                            product.getCategoryName(),
                            product.getQuantitySold(),
                            product.getTotalRevenue()
                    );
                }

                showAlert("Report exported successfully", Alert.AlertType.INFORMATION);
                System.out.println("✅ CSV report exported to: " + file.getAbsolutePath());
            } catch (IOException e) {
                showAlert("Error exporting CSV", Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    // ==================== CATEGORY SALES TAB ====================

    @FXML
    private void handleLoadCategoryReport() {
        LocalDate startDate = categoryStartDate.getValue();
        LocalDate endDate = categoryEndDate.getValue();

        if (startDate == null || endDate == null) {
            showAlert("Please select date range", Alert.AlertType.WARNING);
            return;
        }

        if (startDate.isAfter(endDate)) {
            showAlert("Start date must be before end date", Alert.AlertType.WARNING);
            return;
        }

        try {
            currentCategoryReport = reportService.getSalesByCategory(startDate, endDate);
            ObservableList<ProductSalesReport> data = FXCollections.observableArrayList(currentCategoryReport);
            categorySalesTable.setItems(data);

            categoryResultLabel.setText("Showing " + currentCategoryReport.size() + " categories");
        } catch (Exception e) {
            System.err.println("❌ Error loading category report: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error loading report", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleExportCategoriesCSV() {
        if (currentCategoryReport == null || currentCategoryReport.isEmpty()) {
            showAlert("Please load category report first", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Categories CSV Report");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName("category_sales_" + LocalDate.now() + ".csv");

        File file = fileChooser.showSaveDialog(SceneManager.getInstance().getPrimaryStage());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Sales by Category Report - " + LocalDate.now());
                writer.println("Category,Quantity Sold,Total Revenue");

                for (ProductSalesReport category : currentCategoryReport) {
                    writer.printf("%s,%d,%s%n",
                            category.getCategoryName(),
                            category.getQuantitySold(),
                            category.getTotalRevenue()
                    );
                }

                showAlert("Report exported successfully", Alert.AlertType.INFORMATION);
                System.out.println("✅ CSV report exported to: " + file.getAbsolutePath());
            } catch (IOException e) {
                showAlert("Error exporting CSV", Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    // ==================== MONTHLY TRENDS TAB ====================

    @FXML
    private void handleLoadMonthlyTrends() {
        try {
            currentMonthlyTrends = reportService.getMonthlySalesTrends();
            ObservableList<SalesReport> data = FXCollections.observableArrayList(currentMonthlyTrends);
            monthlyTrendsTable.setItems(data);

            trendsResultLabel.setText("Showing last 12 months of sales trends");
        } catch (Exception e) {
            System.err.println("❌ Error loading monthly trends: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error loading trends", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleExportTrendsCSV() {
        if (currentMonthlyTrends == null || currentMonthlyTrends.isEmpty()) {
            showAlert("Please load monthly trends first", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Trends CSV Report");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        fileChooser.setInitialFileName("monthly_trends_" + LocalDate.now() + ".csv");

        File file = fileChooser.showSaveDialog(SceneManager.getInstance().getPrimaryStage());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Monthly Sales Trends Report - " + LocalDate.now());
                writer.println("Month,Total Orders,Delivered,Pending,Total Revenue,Average Order Value");

                for (SalesReport report : currentMonthlyTrends) {
                    writer.printf("%s,%d,%d,%d,%s,%s%n",
                            report.getFormattedDate(),
                            report.getTotalOrders(),
                            report.getDeliveredOrders(),
                            report.getPendingOrders(),
                            report.getTotalRevenue(),
                            report.getAverageOrderValue()
                    );
                }

                showAlert("Report exported successfully", Alert.AlertType.INFORMATION);
                System.out.println("✅ CSV report exported to: " + file.getAbsolutePath());
            } catch (IOException e) {
                showAlert("Error exporting CSV", Alert.AlertType.ERROR);
                e.printStackTrace();
            }
        }
    }

    // ==================== NAVIGATION ====================

    @FXML
    private void handleBackToDashboard() {
        SceneManager.getInstance().switchScene(
                "admin_dashboard.fxml",
                "Admin Dashboard - Wonderland Toy Store",
                currentAdmin
        );
    }

    @FXML
    private void handleLogout() {
        SceneManager.getInstance().logout();
    }

    // ==================== UTILITIES ====================

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

