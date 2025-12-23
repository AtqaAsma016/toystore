package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.CartItem;
import com.example.wonderlandtoystore.models.Order;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.CartService;
import com.example.wonderlandtoystore.services.OrderService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Controller for the checkout page.
 */
public class CheckoutController {

    @FXML private Label userLabel;
    @FXML private TextField fullNameField;
    @FXML private TextField phoneField;
    @FXML private TextField address1Field;
    @FXML private TextField address2Field;
    @FXML private TextField cityField;
    @FXML private TextField stateField;
    @FXML private TextField zipField;
    @FXML private TextField countryField;
    @FXML private TextArea instructionsArea;
    @FXML private VBox orderItemsContainer;
    @FXML private Label itemCountLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label shippingLabel;
    @FXML private Label totalLabel;
    @FXML private Button placeOrderButton;

    private final CartService cartService;
    private final OrderService orderService;
    private User currentUser;
    private List<CartItem> cartItems;
    private CartService.CartSummary cartSummary;

    public CheckoutController() {
        this.cartService = new CartService();
        this.orderService = new OrderService();
    }

    @FXML
    private void initialize() {
        currentUser = SceneManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            userLabel.setText("Welcome, " + currentUser.getFullName());

            // Pre-fill name from user account
            fullNameField.setText(currentUser.getFullName());

            loadCheckoutData();
        } else {
            showAlert("Please login to continue", Alert.AlertType.ERROR);
            SceneManager.getInstance().switchScene("login.fxml", "Login", null);
        }
    }

    /**
     * Loads cart data for checkout.
     */
    private void loadCheckoutData() {
        // Validate cart before loading
        CartService.ValidationResult validation = cartService.validateCart(currentUser.getUserId());

        if (!validation.isValid()) {
            showAlert(validation.getMessage(), Alert.AlertType.WARNING);
            SceneManager.getInstance().switchScene("cart.fxml", "Shopping Cart", currentUser);
            return;
        }

        // ✅ NEW: Check for price changes
        java.util.List<CartItem> priceChanges = cartService.validateCartPrices(currentUser.getUserId());
        if (!priceChanges.isEmpty()) {
            StringBuilder message = new StringBuilder("⚠️  Price changes detected:\n\n");
            for (CartItem item : priceChanges) {
                message.append(item.getToyName()).append("\n");
            }
            message.append("\nWould you like to update to current prices?");

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Price Update");
            alert.setHeaderText("Product Prices Have Changed");
            alert.setContentText(message.toString());

            var result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                cartService.refreshCartItemPrices(currentUser.getUserId());
                System.out.println("✅ Cart prices refreshed");
            }
        }

        cartItems = cartService.getCartItems(currentUser.getUserId());

        if (cartItems.isEmpty()) {
            showAlert("Your cart is empty", Alert.AlertType.WARNING);
            SceneManager.getInstance().switchScene("cart.fxml", "Shopping Cart", currentUser);
            return;
        }

        displayOrderItems();
        updateOrderSummary();
    }

    /**
     * Displays order items for review.
     */
    private void displayOrderItems() {
        orderItemsContainer.getChildren().clear();

        for (CartItem item : cartItems) {
            HBox itemRow = createOrderItemRow(item);
            orderItemsContainer.getChildren().add(itemRow);
        }
    }

    /**
     * Creates an order item row.
     */
    private HBox createOrderItemRow(CartItem item) {
        HBox row = new HBox(15);
        row.getStyleClass().add("order-item-row");
        row.setAlignment(Pos.CENTER_LEFT);

        // Item details
        VBox detailsBox = new VBox(5);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label nameLabel = new Label(item.getToyName());
        nameLabel.getStyleClass().add("order-item-name");

        Label detailsLabel = new Label("Quantity: " + item.getQuantity() + " × " + item.getFormattedPrice());
        detailsLabel.getStyleClass().add("order-item-details");

        detailsBox.getChildren().addAll(nameLabel, detailsLabel);

        // Subtotal
        Label subtotalLabel = new Label(item.getFormattedSubtotal());
        subtotalLabel.getStyleClass().add("order-item-price");

        row.getChildren().addAll(detailsBox, subtotalLabel);
        return row;
    }

    /**
     * Updates the order summary.
     */
    private void updateOrderSummary() {
        cartSummary = cartService.getCartSummary(currentUser.getUserId());

        int totalItems = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        itemCountLabel.setText(totalItems + (totalItems == 1 ? " item" : " items"));

        subtotalLabel.setText(cartSummary.getFormattedSubtotal());
        taxLabel.setText(cartSummary.getFormattedTax());
        shippingLabel.setText(cartSummary.getFormattedShipping());
        totalLabel.setText(cartSummary.getFormattedTotal());
    }

    /**
     * Handles place order action.
     */
    @FXML
    private void handlePlaceOrder() {
        // Validate form
        if (!validateForm()) {
            return;
        }

        // Build shipping address
        String shippingAddress = buildShippingAddress();

        // Disable button to prevent double-click
        placeOrderButton.setDisable(true);

        // Place the order
        Order order = orderService.placeOrder(currentUser.getUserId(), shippingAddress);

        if (order != null) {
            // Show success message
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Order Placed Successfully!");
            success.setHeaderText("🎉 Thank you for your order!");
            success.setContentText(
                    "Order ID: #" + order.getOrderId() + "\n" +
                            "Total: " + order.getFormattedTotal() + "\n\n" +
                            "You will receive a confirmation email shortly.\n" +
                            "Track your order from the Order History page."
            );
            success.showAndWait();

            // Navigate to order confirmation or dashboard
            SceneManager.getInstance().switchScene("dashboard.fxml", "Wonderland Toy Store", currentUser);
        } else {
            placeOrderButton.setDisable(false);
            showAlert("Failed to place order. Please try again.", Alert.AlertType.ERROR);
        }
    }

    /**
     * Validates the checkout form.
     */
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (fullNameField.getText().trim().isEmpty()) {
            errors.append("• Full name is required\n");
        }

        if (phoneField.getText().trim().isEmpty()) {
            errors.append("• Phone number is required\n");
        }

        if (address1Field.getText().trim().isEmpty()) {
            errors.append("• Address line 1 is required\n");
        }

        if (cityField.getText().trim().isEmpty()) {
            errors.append("• City is required\n");
        }

        if (stateField.getText().trim().isEmpty()) {
            errors.append("• State/Province is required\n");
        }

        if (zipField.getText().trim().isEmpty()) {
            errors.append("• ZIP/Postal code is required\n");
        }

        if (countryField.getText().trim().isEmpty()) {
            errors.append("• Country is required\n");
        }

        if (errors.length() > 0) {
            showAlert("Please fill in all required fields:\n\n" + errors.toString(), Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    /**
     * Builds the shipping address string.
     */
    private String buildShippingAddress() {
        StringBuilder address = new StringBuilder();

        address.append(fullNameField.getText().trim()).append("\n");
        address.append(phoneField.getText().trim()).append("\n");
        address.append(address1Field.getText().trim()).append("\n");

        if (!address2Field.getText().trim().isEmpty()) {
            address.append(address2Field.getText().trim()).append("\n");
        }

        address.append(cityField.getText().trim()).append(", ");
        address.append(stateField.getText().trim()).append(" ");
        address.append(zipField.getText().trim()).append("\n");
        address.append(countryField.getText().trim());

        if (!instructionsArea.getText().trim().isEmpty()) {
            address.append("\n\nDelivery Instructions:\n");
            address.append(instructionsArea.getText().trim());
        }

        return address.toString();
    }

    /**
     * Handles back to cart action.
     */
    @FXML
    private void handleBackToCart() {
        SceneManager.getInstance().switchScene("cart.fxml", "Shopping Cart", currentUser);
    }

    /**
     * Shows an alert dialog.
     */
    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Checkout");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}