package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.dao.UserDAO;
import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.Order.OrderStatus;
import com.example.wonderlandtoystore.models.OrderItem;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.OrderService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the admin view orders page.
 */
public class AdminViewOrdersController {

    @FXML
    private Label adminLabel;
    @FXML
    private ComboBox<String> statusFilterCombo;
    @FXML
    private TextField searchField;
    @FXML
    private Label resultsLabel;

    // Table
    @FXML
    private TableView<Order> ordersTable;
    @FXML
    private TableColumn<Order, String> orderIdColumn;
    @FXML
    private TableColumn<Order, String> orderDateColumn;
    @FXML
    private TableColumn<Order, String> customerColumn;
    @FXML
    private TableColumn<Order, String> itemsColumn;
    @FXML
    private TableColumn<Order, String> subtotalColumn;
    @FXML
    private TableColumn<Order, String> totalColumn;
    @FXML
    private TableColumn<Order, String> statusColumn;
    @FXML
    private TableColumn<Order, Void> actionsColumn;

    private final OrderService orderService;
    private final UserDAO userDAO;
    private User currentAdmin;
    private List<Order> allOrders;
    private List<Order> filteredOrders;

    public AdminViewOrdersController() {
        this.orderService = new OrderService();
        this.userDAO = new UserDAO();
    }

    @FXML
    private void initialize() {
        currentAdmin = SceneManager.getInstance().getCurrentUser();

        if (currentAdmin != null && currentAdmin.isAdmin()) {
            adminLabel.setText(currentAdmin.getFullName());
            setupTable();
            setupFilters();
            loadOrders();
        } else {
            showAlert("Unauthorized access", Alert.AlertType.ERROR);
            SceneManager.getInstance().logout();
        }
    }

    /**
     * Sets up table columns.
     */
    private void setupTable() {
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

        subtotalColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedSubtotal()));

        totalColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedTotal()));

        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().toString()));

        // Status column styling
        statusColumn.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "PENDING" -> setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                        case "PROCESSING" -> setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                        case "SHIPPED" -> setStyle("-fx-text-fill: #9b59b6; -fx-font-weight: bold;");
                        case "DELIVERED" -> setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        case "CANCELLED" -> setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Actions column
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button viewButton = new Button("View Details");
            private final Button updateButton = new Button("Update Status");
            private final HBox buttons = new HBox(5, viewButton, updateButton);

            {
                viewButton.getStyleClass().add("table-btn-edit");
                updateButton.getStyleClass().add("table-btn-edit");
                buttons.setAlignment(Pos.CENTER);

                viewButton.setOnAction(event -> {
                    Order order = getTableView().getItems().get(getIndex());
                    handleViewOrderDetails(order);
                });

                updateButton.setOnAction(event -> {
                    Order order = getTableView().getItems().get(getIndex());
                    handleUpdateStatus(order);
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
     * Sets up filter combo box.
     */
    private void setupFilters() {
        List<String> statuses = new ArrayList<>();
        statuses.add("All Orders");
        for (OrderStatus status : OrderStatus.values()) {
            statuses.add(status.toString());
        }
        statusFilterCombo.setItems(FXCollections.observableArrayList(statuses));
        statusFilterCombo.getSelectionModel().selectFirst();
    }

    /**
     * Loads orders from database.
     */
    private void loadOrders() {
        allOrders = orderService.getAllOrders();
        filteredOrders = new ArrayList<>(allOrders);
        applyFilters();
        displayOrders();
    }

    /**
     * Applies filters.
     */
    private void applyFilters() {
        filteredOrders = new ArrayList<>(allOrders);

        // Status filter
        String selectedStatus = statusFilterCombo.getValue();
        if (selectedStatus != null && !selectedStatus.equals("All Orders")) {
            OrderStatus status = OrderStatus.valueOf(selectedStatus);
            filteredOrders.removeIf(order -> order.getStatus() != status);
        }

        // Search filter
        String searchTerm = searchField.getText().trim().toLowerCase();
        if (!searchTerm.isEmpty()) {
            filteredOrders.removeIf(order -> {
                String orderId = String.valueOf(order.getOrderId());
                User user = userDAO.findById(order.getUserId());
                String customerName = user != null ? user.getFullName().toLowerCase() : "";

                return !orderId.contains(searchTerm) && !customerName.contains(searchTerm);
            });
        }
    }

    /**
     * Displays orders in table.
     */
    private void displayOrders() {
        ordersTable.setItems(FXCollections.observableArrayList(filteredOrders));
        resultsLabel.setText("Showing " + filteredOrders.size() + " of " + allOrders.size() + " orders");
    }

    /**
     * Handles view order details.
     */
    private void handleViewOrderDetails(Order order) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Order Details");
        dialog.setHeaderText("Order #" + order.getOrderId());

        // Build details text
        StringBuilder details = new StringBuilder();
        details.append("Order Date: ").append(order.getFormattedOrderDate()).append("\n");

        User customer = userDAO.findById(order.getUserId());
        details.append("Customer: ").append(customer != null ? customer.getFullName() : "Unknown").append("\n");
        details.append("Email: ").append(customer != null ? customer.getEmail() : "N/A").append("\n\n");

        details.append("Items:\n");
        for (OrderItem item : order.getOrderItems()) {
            details.append("  • ").append(item.getToyName())
                    .append(" x").append(item.getQuantity())
                    .append(" - ").append(item.getFormattedLineTotal())
                    .append("\n");
        }

        details.append("\nSubtotal: ").append(order.getFormattedSubtotal()).append("\n");
        details.append("Tax: ").append(order.getFormattedTax()).append("\n");
        details.append("Shipping: ").append(order.getFormattedShipping()).append("\n");
        details.append("Total: ").append(order.getFormattedTotal()).append("\n\n");

        details.append("Status: ").append(order.getStatus()).append("\n\n");
        details.append("Shipping Address:\n").append(order.getShippingAddress());

        dialog.setContentText(details.toString());
        dialog.showAndWait();
    }

    /**
     * Handles update order status.
     */
    private void handleUpdateStatus(Order order) {
        ChoiceDialog<OrderStatus> dialog = new ChoiceDialog<>(order.getStatus(), OrderStatus.values());
        dialog.setTitle("Update Order Status");
        dialog.setHeaderText("Order #" + order.getOrderId());
        dialog.setContentText("Select new status:");

        dialog.showAndWait().ifPresent(newStatus -> {
            if (newStatus != order.getStatus()) {
                boolean success = orderService.updateOrderStatus(order.getOrderId(), newStatus);

                if (success) {
                    showAlert("Order status updated successfully!", Alert.AlertType.INFORMATION);
                    loadOrders();
                } else {
                    showAlert("Failed to update order status", Alert.AlertType.ERROR);
                }
            }
        });
    }

    /**
     * Filter handlers.
     */
    @FXML
    private void handleFilter() {
        applyFilters();
        displayOrders();
    }

    @FXML
    private void handleSearch() {
        applyFilters();
        displayOrders();
    }

    @FXML
    private void handleClearFilters() {
        statusFilterCombo.getSelectionModel().selectFirst();
        searchField.clear();
        applyFilters();
        displayOrders();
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
        alert.setTitle("View Orders");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}