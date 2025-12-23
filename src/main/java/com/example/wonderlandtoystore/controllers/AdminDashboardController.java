package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.dao.UserDAO;
import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.Toy;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.OrderService;
import com.example.wonderlandtoystore.services.ToyService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for the admin dashboard.
 */
public class AdminDashboardController {

    @FXML private Label adminLabel;
    @FXML private Label systemTimeLabel;
    @FXML private Button lowStockButton;

    // Statistics Labels
    @FXML private Label totalOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalToysLabel;
    @FXML private Label lowStockLabel;
    @FXML private Label outOfStockLabel;
    @FXML private Label totalCategoriesLabel;

    // Recent Orders Table
    @FXML private TableView<Order> recentOrdersTable;
    @FXML private TableColumn<Order, String> orderIdColumn;
    @FXML private TableColumn<Order, String> orderDateColumn;
    @FXML private TableColumn<Order, String> customerColumn;
    @FXML private TableColumn<Order, String> itemsColumn;
    @FXML private TableColumn<Order, String> totalColumn;
    @FXML private TableColumn<Order, String> statusColumn;

    // Low Stock Table
    @FXML private TableView<Toy> lowStockTable;
    @FXML private TableColumn<Toy, String> toyIdColumn;
    @FXML private TableColumn<Toy, String> toyNameColumn;
    @FXML private TableColumn<Toy, String> categoryColumn;
    @FXML private TableColumn<Toy, String> stockColumn;
    @FXML private TableColumn<Toy, String> priceColumn;
    @FXML private Label noLowStockLabel;

    private final OrderService orderService;
    private final ToyService toyService;
    private final UserDAO userDAO;
    private User currentAdmin;
    private Timeline clockTimeline;

    public AdminDashboardController() {
        this.orderService = new OrderService();
        this.toyService = new ToyService();
        this.userDAO = new UserDAO();
    }

    @FXML
    private void initialize() {
        currentAdmin = SceneManager.getInstance().getCurrentUser();

        if (currentAdmin != null && currentAdmin.isAdmin()) {
            adminLabel.setText(currentAdmin.getFullName());
            setupTables();
            loadDashboardData();
            startClock();
        } else {
            showAlert("Unauthorized access", Alert.AlertType.ERROR);
            SceneManager.getInstance().logout();
        }
    }

    /**
     * Sets up table columns.
     */
    private void setupTables() {
        // Recent Orders Table
        orderIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty("#" + cellData.getValue().getOrderId()));

        orderDateColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedOrderDate()));

        customerColumn.setCellValueFactory(cellData -> {
            User user = userDAO.findById(cellData.getValue().getUserId());
            return new SimpleStringProperty(user != null ? user.getFullName() : "Unknown");
        });

        itemsColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getTotalItems())));

        totalColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedTotal()));

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().toString()));

        // Low Stock Table
        toyIdColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getToyId())));

        toyNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getToyName()));

        categoryColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCategoryName()));

        stockColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getStockQuantity())));

        priceColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedPrice()));
    }

    /**
     * Loads dashboard data.
     */
    private void loadDashboardData() {
        loadStatistics();
        loadRecentOrders();
        loadLowStockAlerts();
    }

    /**
     * Loads statistics for dashboard cards.
     */
    private void loadStatistics() {
        // Order statistics
        OrderService.OrderStatistics orderStats = orderService.getOrderStatistics();
        totalOrdersLabel.setText(String.valueOf(orderStats.getTotalOrders()));
        pendingOrdersLabel.setText(String.valueOf(orderStats.getPendingOrders()));
        totalRevenueLabel.setText(orderStats.getFormattedRevenue());

        // Customer count
        List<User> customers = userDAO.getAllCustomers();
        totalCustomersLabel.setText(String.valueOf(customers.size()));

        // Toy statistics
        List<Toy> allToys = toyService.getAllToys();
        totalToysLabel.setText(String.valueOf(allToys.size()));

        List<Toy> lowStockToys = toyService.getLowStockToys();
        lowStockLabel.setText(String.valueOf(lowStockToys.size()));

        List<Toy> outOfStockToys = toyService.getOutOfStockToys();
        outOfStockLabel.setText(String.valueOf(outOfStockToys.size()));

        // Category count
        int categoryCount = toyService.getAllCategories().size();
        totalCategoriesLabel.setText(String.valueOf(categoryCount));

        // Update low stock button
        int lowStockCount = lowStockToys.size();
        lowStockButton.setText("⚠️ Low Stock Alerts (" + lowStockCount + ")");
    }

    /**
     * Loads recent orders into the table.
     */
    private void loadRecentOrders() {
        List<Order> allOrders = orderService.getAllOrders();

        // Get the 10 most recent orders
        List<Order> recentOrders = allOrders.stream()
                .limit(10)
                .toList();

        recentOrdersTable.setItems(FXCollections.observableArrayList(recentOrders));
    }

    /**
     * Loads low stock items into the table.
     */
    private void loadLowStockAlerts() {
        List<Toy> lowStockToys = toyService.getLowStockToys();

        if (lowStockToys.isEmpty()) {
            lowStockTable.setVisible(false);
            lowStockTable.setManaged(false);
            noLowStockLabel.setVisible(true);
            noLowStockLabel.setManaged(true);
        } else {
            lowStockTable.setVisible(true);
            lowStockTable.setManaged(true);
            noLowStockLabel.setVisible(false);
            noLowStockLabel.setManaged(false);
            lowStockTable.setItems(FXCollections.observableArrayList(lowStockToys));
        }
    }

    /**
     * Starts the system clock.
     */
    private void startClock() {
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss");
            systemTimeLabel.setText(now.format(formatter));
        }));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    /**
     * Navigation handlers.
     */
    @FXML
    private void handleDashboard() {
        // Already on dashboard
    }

    @FXML
    private void handleManageToys() {
        SceneManager.getInstance().switchScene("admin_manage_toys.fxml", "Manage Toys", currentAdmin);
    }

    @FXML
    private void handleManageCategories() {
        SceneManager.getInstance().switchScene("admin_manage_categories.fxml", "Manage Categories", currentAdmin);
    }

    @FXML
    private void handleViewOrders() {
        SceneManager.getInstance().switchScene("admin_view_orders.fxml", "View Orders", currentAdmin);
    }

    @FXML
    private void handleViewCustomers() {
        SceneManager.getInstance().switchScene("admin_view_customers.fxml", "View Customers", currentAdmin);
    }

    @FXML
    private void handleLowStock() {
        showAlert(
                "Low stock items are displayed below.\nClick 'Manage Inventory' to update stock levels.",
                Alert.AlertType.INFORMATION
        );
    }

    /**
     * Quick action handlers.
     */
    @FXML
    private void handleAddToy() {
        handleManageToys();
    }

    @FXML
    private void handleAddCategory() {
        handleManageCategories();
    }

    @FXML
    private void handleGenerateReport() {
        SceneManager.getInstance().switchScene("admin_reports.fxml", "Sales Reports", currentAdmin);
    }

    @FXML
    private void handleRefresh() {
        loadDashboardData();
        showAlert("Dashboard data refreshed successfully!", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleLogout() {
        if (clockTimeline != null) {
            clockTimeline.stop();
        }
        SceneManager.getInstance().logout();
    }

    /**
     * Shows an alert dialog.
     */
    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Admin Dashboard");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
