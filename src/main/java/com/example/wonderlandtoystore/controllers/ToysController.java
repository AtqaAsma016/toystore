package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.Category;
import com.example.wonderlandtoystore.models.Toy;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.CartService;
import com.example.wonderlandtoystore.services.ToyService;
import com.example.wonderlandtoystore.utils.SceneManager;
import com.example.wonderlandtoystore.utils.ImageMapper; // ✨ ADD THIS IMPORT
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Controller for the toys listing page.
 */
public class ToysController {

    @FXML private Label userLabel;
    @FXML private Button cartButton;
    @FXML private TextField searchField;
    @FXML private VBox categoryContainer;
    @FXML private CheckBox inStockCheckbox;
    @FXML private Label resultsLabel;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private GridPane toysGrid;
    @FXML private VBox noResultsBox;

    private final ToyService toyService;
    private final CartService cartService;
    private User currentUser;
    private List<Toy> allToys;
    private List<Toy> filteredToys;
    private Integer selectedCategoryId = null;
    private List<Button> categoryButtons;

    public ToysController() {
        this.toyService = new ToyService();
        this.cartService = new CartService();
        this.categoryButtons = new ArrayList<>();
    }

    @FXML
    private void initialize() {
        currentUser = SceneManager.getInstance().getCurrentUser();

        if (currentUser != null) {
            userLabel.setText("Welcome, " + currentUser.getFullName());
            updateCartButton();
        }

        loadCategories();
        loadToys();
        sortComboBox.getSelectionModel().select(0);
    }

    private void loadCategories() {
        List<Category> categories = toyService.getAllCategories();

        for (Category category : categories) {
            Button categoryBtn = new Button(category.getCategoryName());
            categoryBtn.getStyleClass().add("category-button");
            categoryBtn.setMaxWidth(Double.MAX_VALUE);
            categoryBtn.setOnAction(e -> handleCategoryFilter(category.getCategoryId(), categoryBtn));

            categoryContainer.getChildren().add(categoryBtn);
            categoryButtons.add(categoryBtn);
        }
    }

    private void loadToys() {
        allToys = toyService.getAllToys();
        filteredToys = new ArrayList<>(allToys);
        applyFilters();
        displayToys();
    }

    private void applyFilters() {
        filteredToys = new ArrayList<>(allToys);

        if (selectedCategoryId != null) {
            filteredToys.removeIf(toy -> toy.getCategoryId() != selectedCategoryId);
        }

        String searchTerm = searchField.getText().trim();
        if (!searchTerm.isEmpty()) {
            filteredToys.removeIf(toy ->
                    !toy.getToyName().toLowerCase().contains(searchTerm.toLowerCase()));
        }

        if (inStockCheckbox.isSelected()) {
            filteredToys.removeIf(toy -> !toy.isInStock());
        }

        applySorting();
        updateResultsLabel();
    }

    private void applySorting() {
        String sortOption = sortComboBox.getValue();
        if (sortOption == null) return;

        switch (sortOption) {
            case "Name (A-Z)" -> filteredToys.sort(Comparator.comparing(Toy::getToyName));
            case "Name (Z-A)" -> filteredToys.sort(Comparator.comparing(Toy::getToyName).reversed());
            case "Price (Low to High)" -> filteredToys.sort(Comparator.comparing(Toy::getPrice));
            case "Price (High to Low)" -> filteredToys.sort(Comparator.comparing(Toy::getPrice).reversed());
            case "Stock (High to Low)" -> filteredToys.sort(Comparator.comparing(Toy::getStockQuantity).reversed());
        }
    }

    private void displayToys() {
        toysGrid.getChildren().clear();

        if (filteredToys.isEmpty()) {
            noResultsBox.setVisible(true);
            noResultsBox.setManaged(true);
            toysGrid.setVisible(false);
            return;
        }

        noResultsBox.setVisible(false);
        noResultsBox.setManaged(false);
        toysGrid.setVisible(true);

        int columns = 3;
        int row = 0;
        int col = 0;

        for (Toy toy : filteredToys) {
            VBox toyCard = createToyCard(toy);
            toysGrid.add(toyCard, col, row);

            col++;
            if (col >= columns) {
                col = 0;
                row++;
            }
        }
    }

    /**
     * Creates a toy card UI component with proper image loading.
     * ✨ NOW USES ImageMapper to get the correct image for each toy
     */
    private VBox createToyCard(Toy toy) {
        VBox card = new VBox(10);
        card.getStyleClass().add("toy-card");
        card.setPrefWidth(250);
        card.setAlignment(Pos.TOP_CENTER);

        // Image with improved loading
        ImageView imageView = new ImageView();
        imageView.setFitWidth(220);
        imageView.setFitHeight(220);
        imageView.setPreserveRatio(true);
        imageView.getStyleClass().add("toy-image");

        // ✨ USE ImageMapper to get the correct image based on toy name/category
        String mappedImage = ImageMapper.getImageForToy(
                toy.getToyName(),
                toy.getCategoryName(),
                toy.getImageUrl()
        );

        // Try to load the mapped image
        try {
            String imagePath = "/assets/images/" + mappedImage;
            Image image = new Image(getClass().getResourceAsStream(imagePath));

            if (image.isError()) {
                System.err.println("Failed to load image: " + imagePath + " for toy: " + toy.getToyName());
                loadPlaceholderImage(imageView);
            } else {
                imageView.setImage(image);
                System.out.println("✅ Loaded image: " + mappedImage + " for toy: " + toy.getToyName());
            }
        } catch (Exception e) {
            System.err.println("Error loading image for " + toy.getToyName() + ": " + e.getMessage());
            loadPlaceholderImage(imageView);
        }

        // Category badge
        Label categoryLabel = new Label(toy.getCategoryName());
        categoryLabel.getStyleClass().add("toy-category");

        // Name
        Label nameLabel = new Label(toy.getToyName());
        nameLabel.getStyleClass().add("toy-name");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(220);

        // Price
        Label priceLabel = new Label(toy.getFormattedPrice());
        priceLabel.getStyleClass().add("toy-price");

        // Stock status
        Label stockLabel = new Label(toy.getStockStatus());
        stockLabel.getStyleClass().add("toy-stock");
        if (toy.getStockQuantity() == 0) {
            stockLabel.getStyleClass().add("toy-stock-out");
        } else if (toy.isLowStock(5)) {
            stockLabel.getStyleClass().add("toy-stock-low");
        }

        // Buttons
        Button addToCartBtn = new Button("🛒 Add to Cart");
        addToCartBtn.getStyleClass().add("btn-add-cart");
        addToCartBtn.setMaxWidth(Double.MAX_VALUE);
        addToCartBtn.setDisable(!toy.isInStock());
        addToCartBtn.setOnAction(e -> handleAddToCart(toy));

        Button viewDetailsBtn = new Button("👁 View Details");
        viewDetailsBtn.getStyleClass().add("btn-view-details");
        viewDetailsBtn.setMaxWidth(Double.MAX_VALUE);
        viewDetailsBtn.setOnAction(e -> handleViewDetails(toy));

        card.getChildren().addAll(
                imageView,
                categoryLabel,
                nameLabel,
                priceLabel,
                stockLabel,
                addToCartBtn,
                viewDetailsBtn
        );

        return card;
    }

    /**
     * Loads a placeholder image when the actual image is not found.
     */
    private void loadPlaceholderImage(ImageView imageView) {
        String[] placeholders = {
                "/assets/images/hero1.jpg",
                "/assets/images/hero2.jpg",
                "/assets/images/hero3.jpg",
                "/assets/images/age_0_2.jpg"
        };

        for (String placeholder : placeholders) {
            try {
                Image image = new Image(getClass().getResourceAsStream(placeholder));
                if (!image.isError()) {
                    imageView.setImage(image);
                    return;
                }
            } catch (Exception e) {
                // Try next placeholder
            }
        }

        System.err.println("Could not load any placeholder image");
    }

    private void handleCategoryFilter(int categoryId, Button clickedButton) {
        categoryButtons.forEach(btn -> btn.getStyleClass().remove("category-button-active"));
        clickedButton.getStyleClass().add("category-button-active");

        selectedCategoryId = categoryId;
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleSearch() {
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleShowAll() {
        selectedCategoryId = null;
        categoryButtons.forEach(btn -> btn.getStyleClass().remove("category-button-active"));
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleFilterChange() {
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleSort() {
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleClearFilters() {
        searchField.clear();
        inStockCheckbox.setSelected(false);
        selectedCategoryId = null;
        categoryButtons.forEach(btn -> btn.getStyleClass().remove("category-button-active"));
        sortComboBox.getSelectionModel().select(0);
        applyFilters();
        displayToys();
    }

    private void handleAddToCart(Toy toy) {
        if (currentUser == null) {
            showAlert("Please login to add items to cart", Alert.AlertType.WARNING);
            return;
        }

        boolean success = cartService.addToCart(currentUser.getUserId(), toy.getToyId(), 1);

        if (success) {
            showAlert("✅ " + toy.getToyName() + " added to cart!", Alert.AlertType.INFORMATION);
            updateCartButton();
        } else {
            showAlert("Failed to add item to cart", Alert.AlertType.ERROR);
        }
    }

    private void handleViewDetails(Toy toy) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Toy Details");
        dialog.setHeaderText(toy.getToyName());

        StringBuilder details = new StringBuilder();
        details.append("Category: ").append(toy.getCategoryName()).append("\n");
        details.append("Price: ").append(toy.getFormattedPrice()).append("\n");
        details.append("Stock: ").append(toy.getStockQuantity()).append(" available\n");
        details.append("Status: ").append(toy.getStockStatus()).append("\n\n");
        details.append("Description:\n").append(toy.getDescription());

        dialog.setContentText(details.toString());
        dialog.showAndWait();
    }

    private void updateCartButton() {
        if (currentUser != null) {
            int count = cartService.getCartItemCount(currentUser.getUserId());
            cartButton.setText("🛒 Cart (" + count + ")");
        }
    }

    private void updateResultsLabel() {
        String text = "Showing " + filteredToys.size() + " of " + allToys.size() + " toys";
        if (selectedCategoryId != null) {
            text += " in selected category";
        }
        resultsLabel.setText(text);
    }

    @FXML
    private void handleHome() {
        SceneManager.getInstance().switchScene("dashboard.fxml", "Wonderland Toy Store", currentUser);
    }

    @FXML
    private void handleCart() {
        SceneManager.getInstance().switchScene("cart.fxml", "Shopping Cart", currentUser);
    }

    @FXML
    private void handleLogout() {
        SceneManager.getInstance().logout();
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Wonderland Toy Store");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}