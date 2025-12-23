package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.dao.UserDAO;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.OrderService;
import com.example.wonderlandtoystore.utils.SceneManager;
import com.example.wonderlandtoystore.utils.CSVExporter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for admin view customers page.
 */
public class AdminViewCustomersController {

    @FXML private Label adminLabel;
    @FXML private TextField searchField;
    @FXML private Label resultsLabel;

    // Table
    @FXML private TableView<User> customersTable;
    @FXML private TableColumn<User, String> idColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> ordersColumn;
    @FXML private TableColumn<User, String> totalSpentColumn;
    @FXML private TableColumn<User, String> joinedColumn;
    @FXML private TableColumn<User, Void> actionsColumn;

    private final UserDAO userDAO;
    private final OrderService orderService;
    private User currentAdmin;
    private List<User> allCustomers;
    private List<User> filteredCustomers;

    public AdminViewCustomersController() {
        this.userDAO = new UserDAO();
        this.orderService = new OrderService();
    }

    @FXML private Label totalCustomersLabel;
    @FXML private Label activeCustomersLabel;
    @FXML private Label totalRevenueLabel;

    @FXML
    private void initialize() {
        currentAdmin = SceneManager.getInstance().getCurrentUser();

        if (currentAdmin != null && currentAdmin.isAdmin()) {
            adminLabel.setText(currentAdmin.getFullName());
            setupTable();
            loadCustomers();
            loadStatistics();
        } else {
            showAlert("Unauthorized access", Alert.AlertType.ERROR);
            SceneManager.getInstance().logout();
        }
    }

    /**
     * Loads customer statistics.
     */
    private void loadStatistics() {
        // Total customers
        totalCustomersLabel.setText(String.valueOf(allCustomers.size()));

        // Active customers (customers who have placed at least one order)
        long activeCustomers = allCustomers.stream()
                .filter(customer -> orderService.getUserOrders(customer.getUserId()).size() > 0)
                .count();
        activeCustomersLabel.setText(String.valueOf(activeCustomers));

        // Total revenue from all customers
        double totalRevenue = allCustomers.stream()
                .mapToDouble(customer -> orderService.getUserTotalSpent(customer.getUserId()))
                .sum();
        totalRevenueLabel.setText(String.format("$%.2f", totalRevenue));
    }

    /**
     * Sets up table columns.
     */
    private void setupTable() {
        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getUserId())));

        fullNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFullName()));

        usernameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getUsername()));

        emailColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmail()));

        // Orders count
        ordersColumn.setCellValueFactory(cellData -> {
            int orderCount = orderService.getUserOrders(cellData.getValue().getUserId()).size();
            return new SimpleStringProperty(String.valueOf(orderCount));
        });

        // Total spent
        totalSpentColumn.setCellValueFactory(cellData -> {
            double totalSpent = orderService.getUserTotalSpent(cellData.getValue().getUserId());
            return new SimpleStringProperty(String.format("$%.2f", totalSpent));
        });

        // Join date
        joinedColumn.setCellValueFactory(cellData -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            return new SimpleStringProperty(cellData.getValue().getCreatedAt().format(formatter));
        });

        // Actions column
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button viewButton = new Button("View Details");
            private final Button ordersButton = new Button("View Orders");
            private final HBox buttons = new HBox(5, viewButton, ordersButton);

            {
                viewButton.getStyleClass().add("table-btn-edit");
                ordersButton.getStyleClass().add("table-btn-edit");
                buttons.setAlignment(Pos.CENTER);

                viewButton.setOnAction(event -> {
                    User customer = getTableView().getItems().get(getIndex());
                    handleViewDetails(customer);
                });

                ordersButton.setOnAction(event -> {
                    User customer = getTableView().getItems().get(getIndex());
                    handleViewCustomerOrders(customer);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    /**
     * Loads customers from database.
     */
    private void loadCustomers() {
        allCustomers = userDAO.getAllCustomers();
        filteredCustomers = new ArrayList<>(allCustomers);
        applyFilters();
        displayCustomers();
    }

    /**
     * Applies search filter.
     */
    private void applyFilters() {
        filteredCustomers = new ArrayList<>(allCustomers);

        String searchTerm = searchField.getText().trim().toLowerCase();
        if (!searchTerm.isEmpty()) {
            filteredCustomers.removeIf(customer -> {
                String fullName = customer.getFullName().toLowerCase();
                String username = customer.getUsername().toLowerCase();
                String email = customer.getEmail().toLowerCase();

                return !fullName.contains(searchTerm) &&
                        !username.contains(searchTerm) &&
                        !email.contains(searchTerm);
            });
        }
    }

    /**
     * Displays customers in table.
     */
    private void displayCustomers() {
        customersTable.setItems(FXCollections.observableArrayList(filteredCustomers));
        resultsLabel.setText("Showing " + filteredCustomers.size() + " of " + allCustomers.size() + " customers");
    }

    /**
     * Handles search action.
     */
    @FXML
    private void handleSearch() {
        applyFilters();
        displayCustomers();
    }

    /**
     * Handles clear search.
     */
    @FXML
    private void handleClearSearch() {
        searchField.clear();
        applyFilters();
        displayCustomers();
    }

    /**
     * Handles view customer details.
     */
    private void handleViewDetails(User customer) {
        int orderCount = orderService.getUserOrders(customer.getUserId()).size();
        double totalSpent = orderService.getUserTotalSpent(customer.getUserId());

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Customer Details");
        dialog.setHeaderText(customer.getFullName());

        StringBuilder details = new StringBuilder();
        details.append("Customer ID: ").append(customer.getUserId()).append("\n");
        details.append("Username: ").append(customer.getUsername()).append("\n");
        details.append("Email: ").append(customer.getEmail()).append("\n");
        details.append("Role: ").append(customer.getRole()).append("\n\n");

        details.append("Statistics:\n");
        details.append("Total Orders: ").append(orderCount).append("\n");
        details.append("Total Spent: $").append(String.format("%.2f", totalSpent)).append("\n");
        details.append("Average Order: $").append(
                orderCount > 0 ? String.format("%.2f", totalSpent / orderCount) : "0.00"
        ).append("\n\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");
        details.append("Member Since: ").append(customer.getCreatedAt().format(formatter));

        dialog.setContentText(details.toString());
        dialog.showAndWait();
    }

    /**
     * Handles view customer orders.
     */
    private void handleViewCustomerOrders(User customer) {
        var orders = orderService.getUserOrders(customer.getUserId());

        if (orders.isEmpty()) {
            showAlert("This customer has no orders yet.", Alert.AlertType.INFORMATION);
            return;
        }

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Customer Orders");
        dialog.setHeaderText(customer.getFullName() + "'s Orders");

        StringBuilder orderDetails = new StringBuilder();
        orderDetails.append("Total Orders: ").append(orders.size()).append("\n\n");

        for (var order : orders) {
            orderDetails.append("Order #").append(order.getOrderId())
                    .append(" - ").append(order.getFormattedOrderDate()).append("\n");
            orderDetails.append("Status: ").append(order.getStatus()).append("\n");
            orderDetails.append("Total: ").append(order.getFormattedTotal()).append("\n");
            orderDetails.append("Items: ").append(order.getTotalItems()).append("\n\n");
        }

        dialog.setContentText(orderDetails.toString());
        dialog.showAndWait();
    }

    /**
     * Handles export customers to CSV.
     */
    @FXML
    private void handleExport() {
        if (allCustomers.isEmpty()) {
            showAlert("No customers to export.", Alert.AlertType.WARNING);
            return;
        }

        // Prepare data with statistics
        int[] orderCounts = new int[allCustomers.size()];
        double[] totalSpent = new double[allCustomers.size()];

        for (int i = 0; i < allCustomers.size(); i++) {
            User customer = allCustomers.get(i);
            orderCounts[i] = orderService.getUserOrders(customer.getUserId()).size();
            totalSpent[i] = orderService.getUserTotalSpent(customer.getUserId());
        }

        // Export with statistics
        javafx.stage.Stage stage = (javafx.stage.Stage) customersTable.getScene().getWindow();
        boolean success = com.example.wonderlandtoystore.utils.CSVExporter.exportCustomersWithStats(
                allCustomers, orderCounts, totalSpent, stage
        );

        if (success) {
            showAlert("✅ Customer data exported successfully!", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Export cancelled or failed.", Alert.AlertType.WARNING);
        }
    }

    /**
     * Handles refresh data.
     */
    @FXML
    private void handleRefresh() {
        loadCustomers();
        showAlert("Customer data refreshed successfully!", Alert.AlertType.INFORMATION);
    }

    /**
     * Navigation handlers.
     */
    @FXML
    private void handleBackToDashboard() {
        SceneManager.getInstance().switchScene("admin_dashboard.fxml", "Admin Dashboard", currentAdmin);
    }

    @FXML
    private void handleLogout() {
        SceneManager.getInstance().logout();
    }

    /**
     * Shows alert dialog.
     */
    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("View Customers");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}