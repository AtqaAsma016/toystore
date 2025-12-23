package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.Order.OrderStatus;
import com.example.wonderlandtoystore.models.OrderItem;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.CartService;
import com.example.wonderlandtoystore.services.OrderService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the order history page.
 */
public class OrderHistoryController {

    @FXML private Label userLabel;
    @FXML private Button cartButton;
    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private Label orderCountLabel;
    @FXML private VBox ordersContainer;
    @FXML private VBox emptyStateBox;

    private final OrderService orderService;
    private final CartService cartService;
    private User currentUser;
    private List<Order> allOrders;
    private List<Order> filteredOrders;

    public OrderHistoryController() {
        this.orderService = new OrderService();
        this.cartService = new CartService();
    }

    @FXML
    private void initialize() {
        currentUser = SceneManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            userLabel.setText("Welcome, " + currentUser.getFullName());
            updateCartButton();
            setupFilters();
            loadOrders();
        } else {
            showEmptyState();
        }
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
        statusFilterCombo.setItems(javafx.collections.FXCollections.observableArrayList(statuses));
        statusFilterCombo.getSelectionModel().selectFirst();
    }

    /**
     * Loads orders from database.
     */
    private void loadOrders() {
        allOrders = orderService.getUserOrders(currentUser.getUserId());
        filteredOrders = new ArrayList<>(allOrders);
        applyFilters();
        displayOrders();
    }

    /**
     * Applies filters.
     */
    private void applyFilters() {
        filteredOrders = new ArrayList<>(allOrders);

        String selectedStatus = statusFilterCombo.getValue();
        if (selectedStatus != null && !selectedStatus.equals("All Orders")) {
            OrderStatus status = OrderStatus.valueOf(selectedStatus);
            filteredOrders.removeIf(order -> order.getStatus() != status);
        }
    }

    /**
     * Displays orders.
     */
    private void displayOrders() {
        ordersContainer.getChildren().clear();

        if (filteredOrders.isEmpty()) {
            showEmptyState();
        } else {
            hideEmptyState();
            for (Order order : filteredOrders) {
                VBox orderCard = createOrderCard(order);
                ordersContainer.getChildren().add(orderCard);
            }
        }

        orderCountLabel.setText(filteredOrders.size() + " order" +
                (filteredOrders.size() == 1 ? "" : "s"));
    }

    /**
     * Creates an order card.
     */
    private VBox createOrderCard(Order order) {
        VBox card = new VBox(15);
        card.getStyleClass().add("order-card");

        // Order Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("order-header");

        VBox headerLeft = new VBox(5);
        HBox.setHgrow(headerLeft, Priority.ALWAYS);

        Label orderIdLabel = new Label("Order #" + order.getOrderId());
        orderIdLabel.getStyleClass().add("order-id");

        Label dateLabel = new Label("Placed on " + order.getFormattedOrderDate());
        dateLabel.getStyleClass().add("order-date");

        headerLeft.getChildren().addAll(orderIdLabel, dateLabel);

        Label statusLabel = new Label(order.getStatus().toString());
        statusLabel.getStyleClass().addAll("order-status",
                "status-" + order.getStatus().toString().toLowerCase());

        header.getChildren().addAll(headerLeft, statusLabel);

        // Separator
        Separator separator1 = new Separator();

        // Order Items Section
        VBox itemsSection = new VBox(10);
        itemsSection.getStyleClass().add("order-items-section");

        Label itemsTitle = new Label("Items (" + order.getTotalItems() + ")");
        itemsTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");

        for (OrderItem item : order.getOrderItems()) {
            HBox itemRow = new HBox(15);
            itemRow.setAlignment(Pos.CENTER_LEFT);
            itemRow.getStyleClass().add("order-item-row");

            VBox itemInfo = new VBox(3);
            HBox.setHgrow(itemInfo, Priority.ALWAYS);

            Label itemName = new Label(item.getToyName());
            itemName.getStyleClass().add("item-name");

            Label itemDetails = new Label("Quantity: " + item.getQuantity() +
                    " × " + item.getFormattedPrice());
            itemDetails.getStyleClass().add("item-details");

            itemInfo.getChildren().addAll(itemName, itemDetails);

            Label itemPrice = new Label(item.getFormattedLineTotal());
            itemPrice.getStyleClass().add("item-price");

            itemRow.getChildren().addAll(itemInfo, itemPrice);
            itemsSection.getChildren().add(itemRow);
        }

        itemsSection.getChildren().add(0, itemsTitle);

        // Separator
        Separator separator2 = new Separator();

        // Order Summary
        VBox summary = new VBox(8);
        summary.getStyleClass().add("order-summary");

        // Subtotal
        HBox subtotalRow = createSummaryRow("Subtotal:", order.getFormattedSubtotal(), false);
        HBox taxRow = createSummaryRow("Tax:", order.getFormattedTax(), false);
        HBox shippingRow = createSummaryRow("Shipping:", order.getFormattedShipping(), false);

        Separator separator3 = new Separator();

        HBox totalRow = createSummaryRow("Total:", order.getFormattedTotal(), true);

        summary.getChildren().addAll(subtotalRow, taxRow, shippingRow, separator3, totalRow);

        // Separator
        Separator separator4 = new Separator();

        // Action Buttons
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_LEFT);

        Button viewDetailsBtn = new Button("View Details");
        viewDetailsBtn.getStyleClass().add("btn-view-details");
        viewDetailsBtn.setOnAction(e -> handleViewDetails(order));

        Button reorderBtn = new Button("Reorder");
        reorderBtn.getStyleClass().add("btn-reorder");
        reorderBtn.setOnAction(e -> handleReorder(order));
        reorderBtn.setDisable(order.getStatus() == OrderStatus.CANCELLED);

        actions.getChildren().addAll(viewDetailsBtn, reorderBtn);

        // Add all sections to card
        card.getChildren().addAll(
                header,
                separator1,
                itemsSection,
                separator2,
                summary,
                separator4,
                actions
        );

        return card;
    }

    /**
     * Creates a summary row.
     */
    private HBox createSummaryRow(String label, String value, boolean isTotal) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("summary-row");

        Label labelNode = new Label(label);
        labelNode.getStyleClass().add(isTotal ? "summary-total-label" : "summary-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label valueNode = new Label(value);
        valueNode.getStyleClass().add(isTotal ? "summary-total-value" : "summary-value");

        row.getChildren().addAll(labelNode, spacer, valueNode);
        return row;
    }

    /**
     * Handles view details.
     */
    private void handleViewDetails(Order order) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Order Details");
        dialog.setHeaderText("Order #" + order.getOrderId());

        StringBuilder details = new StringBuilder();
        details.append("Order Date: ").append(order.getFormattedOrderDate()).append("\n");
        details.append("Status: ").append(order.getStatus()).append("\n\n");

        details.append("Shipping Address:\n");
        details.append(order.getShippingAddress()).append("\n\n");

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
        details.append("Total: ").append(order.getFormattedTotal());

        dialog.setContentText(details.toString());
        dialog.showAndWait();
    }

    /**
     * Handles reorder.
     */
    private void handleReorder(Order order) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Reorder");
        confirmation.setHeaderText("Add these items to your cart?");
        confirmation.setContentText("This will add " + order.getTotalItems() +
                " item(s) from order #" + order.getOrderId() + " to your cart.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean allAdded = true;
                int addedCount = 0;

                for (OrderItem item : order.getOrderItems()) {
                    boolean added = cartService.addToCart(
                            currentUser.getUserId(),
                            item.getToyId(),
                            item.getQuantity()
                    );
                    if (added) {
                        addedCount++;
                    } else {
                        allAdded = false;
                    }
                }

                if (allAdded) {
                    showAlert("All items added to cart successfully!", Alert.AlertType.INFORMATION);
                } else if (addedCount > 0) {
                    showAlert(addedCount + " items added to cart. Some items may be out of stock.",
                            Alert.AlertType.WARNING);
                } else {
                    showAlert("Could not add items to cart. They may be out of stock.",
                            Alert.AlertType.ERROR);
                }

                updateCartButton();
            }
        });
    }

    /**
     * Handles filter change.
     */
    @FXML
    private void handleFilter() {
        applyFilters();
        displayOrders();
    }

    /**
     * Shows empty state.
     */
    private void showEmptyState() {
        ordersContainer.setVisible(false);
        ordersContainer.setManaged(false);
        emptyStateBox.setVisible(true);
        emptyStateBox.setManaged(true);
        orderCountLabel.setText("0 orders");
    }

    /**
     * Hides empty state.
     */
    private void hideEmptyState() {
        ordersContainer.setVisible(true);
        ordersContainer.setManaged(true);
        emptyStateBox.setVisible(false);
        emptyStateBox.setManaged(false);
    }

    /**
     * Updates cart button with item count.
     */
    private void updateCartButton() {
        if (currentUser != null) {
            int count = cartService.getCartItemCount(currentUser.getUserId());
            cartButton.setText("🛒 Cart (" + count + ")");
        }
    }

    /**
     * Navigation handlers.
     */
    @FXML
    private void handleHome() {
        SceneManager.getInstance().switchScene("dashboard.fxml", "Wonderland Toy Store", currentUser);
    }

    @FXML
    private void handleShop() {
        SceneManager.getInstance().switchScene("toys.fxml", "Shop Toys", currentUser);
    }

    @FXML
    private void handleCart() {
        SceneManager.getInstance().switchScene("cart.fxml", "Shopping Cart", currentUser);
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
        alert.setTitle("Order History");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}