package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.CartItem;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.CartService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the shopping cart page with UPDATED pricing display.
 */
public class CartController {

    @FXML private Label userLabel;
    @FXML private Label itemCountLabel;
    @FXML private VBox cartItemsContainer;
    @FXML private VBox emptyCartBox;
    @FXML private Button clearCartButton;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label shippingLabel;
    @FXML private Label totalLabel;
    @FXML private VBox freeShippingBox;
    @FXML private Label freeShippingLabel;
    @FXML private Button checkoutButton;

    private final CartService cartService;
    private User currentUser;
    private List<CartItem> cartItems;

    // ✅ UPDATED FREE SHIPPING THRESHOLD
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("10000.00");  // PKR 10,000

    public CartController() {
        this.cartService = new CartService();
    }

    @FXML
    private void initialize() {
        currentUser = SceneManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            userLabel.setText("Welcome, " + currentUser.getFullName());
            loadCart();
        } else {
            showEmptyCart();
        }
    }

    private void loadCart() {
        cartItems = cartService.getCartItems(currentUser.getUserId());

        if (cartItems.isEmpty()) {
            showEmptyCart();
        } else {
            displayCartItems();
            updateOrderSummary();
        }
    }

    private void showEmptyCart() {
        cartItemsContainer.setVisible(false);
        cartItemsContainer.setManaged(false);
        emptyCartBox.setVisible(true);
        emptyCartBox.setManaged(true);
        clearCartButton.setDisable(true);
        checkoutButton.setDisable(true);

        itemCountLabel.setText("(0 items)");
        subtotalLabel.setText("PKR 0.00");
        taxLabel.setText("PKR 0.00");
        shippingLabel.setText("PKR 0.00");
        totalLabel.setText("PKR 0.00");
    }

    private void displayCartItems() {
        cartItemsContainer.getChildren().clear();
        emptyCartBox.setVisible(false);
        emptyCartBox.setManaged(false);
        cartItemsContainer.setVisible(true);
        cartItemsContainer.setManaged(true);
        clearCartButton.setDisable(false);
        checkoutButton.setDisable(false);

        for (CartItem item : cartItems) {
            HBox itemCard = createCartItemCard(item);
            cartItemsContainer.getChildren().add(itemCard);
        }

        int totalItems = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        itemCountLabel.setText("(" + totalItems + " items)");
    }

    private HBox createCartItemCard(CartItem item) {
        HBox card = new HBox(20);
        card.getStyleClass().add("cart-item-card");
        card.setAlignment(Pos.CENTER_LEFT);

        // Image
        ImageView imageView = new ImageView();
        imageView.setFitWidth(120);
        imageView.setFitHeight(120);
        imageView.setPreserveRatio(true);
        imageView.getStyleClass().add("item-image");

        try {
            Image image = new Image(getClass().getResourceAsStream("/assets/images/" + item.getImageUrl()));
            imageView.setImage(image);
        } catch (Exception e) {
            System.err.println("Image not found: " + item.getImageUrl());
        }

        // Item details
        VBox detailsBox = new VBox(8);
        detailsBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label nameLabel = new Label(item.getToyName());
        nameLabel.getStyleClass().add("item-name");

        Label priceLabel = new Label(item.getFormattedPrice());
        priceLabel.getStyleClass().add("item-price");

        Label stockLabel = new Label("Available: " + item.getStockQuantity() + " in stock");
        stockLabel.getStyleClass().add("item-stock");

        detailsBox.getChildren().addAll(nameLabel, priceLabel, stockLabel);

        // Quantity controls
        VBox quantityBox = new VBox(10);
        quantityBox.setAlignment(Pos.CENTER);

        Label qtyTitle = new Label("Quantity");
        qtyTitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");

        HBox qtyControls = new HBox(0);
        qtyControls.getStyleClass().add("quantity-box");
        qtyControls.setAlignment(Pos.CENTER);

        Button decreaseBtn = new Button("−");
        decreaseBtn.getStyleClass().add("quantity-button");
        decreaseBtn.setDisable(item.getQuantity() <= 1);
        decreaseBtn.setOnAction(e -> handleQuantityChange(item, item.getQuantity() - 1));

        Label qtyLabel = new Label(String.valueOf(item.getQuantity()));
        qtyLabel.getStyleClass().add("quantity-label");

        Button increaseBtn = new Button("+");
        increaseBtn.getStyleClass().add("quantity-button");
        increaseBtn.setDisable(item.getQuantity() >= item.getStockQuantity());
        increaseBtn.setOnAction(e -> handleQuantityChange(item, item.getQuantity() + 1));

        qtyControls.getChildren().addAll(decreaseBtn, qtyLabel, increaseBtn);
        quantityBox.getChildren().addAll(qtyTitle, qtyControls);

        // Subtotal
        VBox subtotalBox = new VBox(5);
        subtotalBox.setAlignment(Pos.CENTER_RIGHT);
        subtotalBox.setPrefWidth(120);

        Label subtotalTitleLabel = new Label("Subtotal");
        subtotalTitleLabel.getStyleClass().add("item-subtotal-label");

        Label subtotalValueLabel = new Label(item.getFormattedSubtotal());
        subtotalValueLabel.getStyleClass().add("item-subtotal-value");

        Button removeBtn = new Button("🗑 Remove");
        removeBtn.getStyleClass().add("btn-remove");
        removeBtn.setOnAction(e -> handleRemoveItem(item));

        subtotalBox.getChildren().addAll(subtotalTitleLabel, subtotalValueLabel, removeBtn);

        card.getChildren().addAll(imageView, detailsBox, quantityBox, subtotalBox);
        return card;
    }

    private void handleQuantityChange(CartItem item, int newQuantity) {
        if (newQuantity < 1 || newQuantity > item.getStockQuantity()) {
            return;
        }

        boolean success = cartService.updateQuantity(item.getCartId(), newQuantity);

        if (success) {
            loadCart();
        } else {
            showAlert("Failed to update quantity", Alert.AlertType.ERROR);
        }
    }

    private void handleRemoveItem(CartItem item) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Item");
        confirmation.setHeaderText("Remove from cart?");
        confirmation.setContentText("Are you sure you want to remove " + item.getToyName() + " from your cart?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = cartService.removeFromCart(item.getCartId());

            if (success) {
                loadCart();
            } else {
                showAlert("Failed to remove item", Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Updates the order summary panel with UPDATED pricing.
     */
    private void updateOrderSummary() {
        CartService.CartSummary summary = cartService.getCartSummary(currentUser.getUserId());

        subtotalLabel.setText(summary.getFormattedSubtotal());
        taxLabel.setText(summary.getFormattedTax());
        shippingLabel.setText(summary.getFormattedShipping());
        totalLabel.setText(summary.getFormattedTotal());

        // Show free shipping info if applicable (updated threshold)
        BigDecimal subtotal = summary.getSubtotal();
        if (subtotal.compareTo(FREE_SHIPPING_THRESHOLD) < 0) {
            BigDecimal amountNeeded = FREE_SHIPPING_THRESHOLD.subtract(subtotal);
            freeShippingLabel.setText(String.format("💰 Add PKR %,.2f more for FREE shipping!", amountNeeded));
            freeShippingBox.setVisible(true);
            freeShippingBox.setManaged(true);
        } else {
            freeShippingBox.setVisible(false);
            freeShippingBox.setManaged(false);
        }
    }

    @FXML
    private void handleClearCart() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Clear Cart");
        confirmation.setHeaderText("Clear your cart?");
        confirmation.setContentText("Are you sure you want to remove all items from your cart?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = cartService.clearCart(currentUser.getUserId());

            if (success) {
                loadCart();
            } else {
                showAlert("Failed to clear cart", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleCheckout() {
        CartService.ValidationResult validation = cartService.validateCart(currentUser.getUserId());

        if (!validation.isValid()) {
            showAlert(validation.getMessage(), Alert.AlertType.WARNING);
            loadCart();
            return;
        }

        SceneManager.getInstance().switchScene("checkout.fxml", "Checkout", currentUser);
    }

    @FXML
    private void handleHome() {
        SceneManager.getInstance().switchScene("dashboard.fxml", "Wonderland Toy Store", currentUser);
    }

    @FXML
    private void handleShop() {
        SceneManager.getInstance().switchScene("toys.fxml", "Shop Toys", currentUser);
    }

    @FXML
    private void handleLogout() {
        SceneManager.getInstance().logout();
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Shopping Cart");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}