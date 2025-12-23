package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.CartService;
import com.example.wonderlandtoystore.services.OrderService;
import com.example.wonderlandtoystore.utils.Database;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Controller for the customer dashboard page.
 */
public class DashboardController {

    @FXML private BorderPane rootPane;
    @FXML private Label totalProductsLabel;
    @FXML private Label totalSalesLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label totalOrdersLabel;
    @FXML private Label userLabel;
    @FXML private Button btnCart;
    @FXML private TextField searchField;
    @FXML private StackPane contentArea;

    private final CartService cartService;
    private final OrderService orderService;
    private User currentUser;

    public DashboardController() {
        this.cartService = new CartService();
        this.orderService = new OrderService();
    }

    // ----------------------------------------
    // INITIALIZATION
    // ----------------------------------------
    @FXML
    public void initialize() {
        currentUser = SceneManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            userLabel.setText("Welcome, " + currentUser.getFullName());
            loadDashboardStats();
            updateCartButton();
        } else {
            userLabel.setText("Welcome, Guest");
        }
    }

    // ----------------------------------------
    // LOAD DATABASE STATISTICS
    // ----------------------------------------
    private void loadDashboardStats() {
        try (Connection conn = Database.getInstance().getConnection()) {

            // Total Products
            try (PreparedStatement stmt1 = conn.prepareStatement("SELECT COUNT(*) FROM toys");
                 ResultSet rs1 = stmt1.executeQuery()) {
                if (rs1.next()) {
                    totalProductsLabel.setText(rs1.getString(1));
                }
            }

            // Total Revenue (all delivered orders)
            try (PreparedStatement stmt2 = conn.prepareStatement(
                    "SELECT COALESCE(SUM(total), 0) FROM orders WHERE status = 'DELIVERED'");
                 ResultSet rs2 = stmt2.executeQuery()) {
                if (rs2.next()) {
                    totalSalesLabel.setText("$" + String.format("%.2f", rs2.getDouble(1)));
                }
            }

            // Total Customers
            try (PreparedStatement stmt3 = conn.prepareStatement(
                    "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'");
                 ResultSet rs3 = stmt3.executeQuery()) {
                if (rs3.next()) {
                    totalCustomersLabel.setText(rs3.getString(1));
                }
            }

            // My Orders Count (if logged in)
            if (currentUser != null && totalOrdersLabel != null) {
                try (PreparedStatement stmt4 = conn.prepareStatement(
                        "SELECT COUNT(*) FROM orders WHERE user_id = ?")) {
                    stmt4.setInt(1, currentUser.getUserId());
                    try (ResultSet rs4 = stmt4.executeQuery()) {
                        if (rs4.next()) {
                            totalOrdersLabel.setText(rs4.getString(1));
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error loading dashboard stats: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ----------------------------------------
    // UPDATE CART BUTTON
    // ----------------------------------------
    private void updateCartButton() {
        if (currentUser != null && btnCart != null) {
            int count = cartService.getCartItemCount(currentUser.getUserId());
            btnCart.setText("🛒 Cart (" + count + ")");
        }
    }

    // ----------------------------------------
    // NAVIGATION METHODS
    // ----------------------------------------

    @FXML
    private void openDashboard() {
        // Already on dashboard - could reload or show home content
        SceneManager.getInstance().switchScene("dashboard.fxml", "Wonderland Toy Store", currentUser);
    }

    @FXML
    private void openProducts() {
        SceneManager.getInstance().switchScene("toys.fxml", "Shop Toys", currentUser);
    }

    @FXML
    private void openOrderHistory() {
        if (currentUser == null) {
            showLoginRequired();
            return;
        }
        SceneManager.getInstance().switchScene("order_history.fxml", "My Orders", currentUser);
    }

    @FXML
    private void openCart() {
        if (currentUser == null) {
            showLoginRequired();
            return;
        }
        SceneManager.getInstance().switchScene("cart.fxml", "Shopping Cart", currentUser);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (!searchTerm.isEmpty()) {
            // Navigate to products page with search term
            // You can pass the search term via SceneManager or another mechanism
            SceneManager.getInstance().switchScene("toys.fxml", "Shop Toys", currentUser);
        } else {
            openProducts();
        }
    }

    @FXML
    private void handleLogout() {
        SceneManager.getInstance().logout();
    }

    // ----------------------------------------
    // LEGACY NAVIGATION (for content area loading)
    // ----------------------------------------

    @FXML
    private void openOrders() {
        loadView("/views/sections/orders.fxml");
    }

    @FXML
    private void openCustomers() {
        loadView("/views/sections/customers.fxml");
    }

    @FXML
    private void openReports() {
        loadView("/views/sections/reports.fxml");
    }

    // ----------------------------------------
    // REUSABLE VIEW LOADER (for contentArea)
    // ----------------------------------------
    private void loadView(String fxmlPath) {
        try {
            Node node = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(node);
        } catch (IOException e) {
            System.err.println("Error loading UI section: " + fxmlPath);
            e.printStackTrace();
        } catch (NullPointerException e) {
            System.err.println("FXML file not found: " + fxmlPath);
            e.printStackTrace();
        }
    }

    // ----------------------------------------
    // HELPER METHODS
    // ----------------------------------------

    private void showLoginRequired() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING
        );
        alert.setTitle("Login Required");
        alert.setHeaderText("Please login to continue");
        alert.setContentText("You need to login to access this feature.");
        alert.showAndWait();

        SceneManager.getInstance().switchScene("login.fxml", "Login", null);
    }
}