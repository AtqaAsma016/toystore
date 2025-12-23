package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.Category;
import com.example.wonderlandtoystore.models.Toy;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.ToyService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the admin manage toys page.
 */
public class AdminManageToysController {

    @FXML private Label adminLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private ComboBox<String> stockFilterCombo;
    @FXML private Label resultsLabel;

    // Table
    @FXML private TableView<Toy> toysTable;
    @FXML private TableColumn<Toy, String> idColumn;
    @FXML private TableColumn<Toy, String> nameColumn;
    @FXML private TableColumn<Toy, String> categoryColumnTable;
    @FXML private TableColumn<Toy, String> priceColumnTable;
    @FXML private TableColumn<Toy, String> stockColumnTable;
    @FXML private TableColumn<Toy, String> statusColumnTable;
    @FXML private TableColumn<Toy, Void> actionsColumn;

    // Form Panel
    @FXML private VBox toyFormPanel;
    @FXML private Label formTitleLabel;
    @FXML private TextField toyIdField;
    @FXML private TextField toyNameField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<Category> categoryCombo;
    @FXML private TextField priceField;
    @FXML private Spinner<Integer> stockSpinner;
    @FXML private TextField imageUrlField;
    @FXML private Label formMessageLabel;
    @FXML private Button saveButton;

    private final ToyService toyService;
    private User currentAdmin;
    private List<Toy> allToys;
    private List<Toy> filteredToys;
    private boolean isEditMode = false;

    public AdminManageToysController() {
        this.toyService = new ToyService();
    }

    @FXML
    private void initialize() {
        currentAdmin = SceneManager.getInstance().getCurrentUser();

        if (currentAdmin != null && currentAdmin.isAdmin()) {
            adminLabel.setText(currentAdmin.getFullName());
            setupTable();
            setupForm();
            loadData();
        } else {
            showAlert("Unauthorized access", Alert.AlertType.ERROR);
            SceneManager.getInstance().logout();
        }
    }

    // ---------------------- TABLE SETUP ----------------------

    private void setupTable() {
        idColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getToyId())));

        nameColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getToyName()));

        categoryColumnTable.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCategoryName()));

        priceColumnTable.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFormattedPrice()));

        stockColumnTable.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getStockQuantity())));

        statusColumnTable.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStockStatus()));

        statusColumnTable.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("Out of Stock")) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (item.contains("Low Stock")) {
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });

        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox buttons = new HBox(5, editButton, deleteButton);

            {
                editButton.getStyleClass().add("table-btn-edit");
                deleteButton.getStyleClass().add("table-btn-delete");
                buttons.setAlignment(Pos.CENTER);

                editButton.setOnAction(event -> {
                    Toy toy = getTableView().getItems().get(getIndex());
                    handleEditToy(toy);
                });

                deleteButton.setOnAction(event -> {
                    Toy toy = getTableView().getItems().get(getIndex());
                    handleDeleteToy(toy);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    // ---------------------- FORM SETUP ----------------------

    private void setupForm() {
        stockSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0)
        );

        List<Category> categories = toyService.getAllCategories();
        categoryCombo.setItems(FXCollections.observableArrayList(categories));

        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("All Categories");
        categories.forEach(c -> categoryNames.add(c.getCategoryName()));

        categoryFilterCombo.setItems(FXCollections.observableArrayList(categoryNames));
        categoryFilterCombo.getSelectionModel().selectFirst();

        stockFilterCombo.getSelectionModel().selectFirst();
    }

    // ---------------------- LOAD + FILTER DATA ----------------------

    private void loadData() {
        allToys = toyService.getAllToys();
        filteredToys = new ArrayList<>(allToys);
        applyFilters();
        displayToys();
    }

    private void applyFilters() {
        filteredToys = new ArrayList<>(allToys);

        String search = searchField.getText().trim().toLowerCase();
        if (!search.isEmpty()) {
            filteredToys.removeIf(toy ->
                    !toy.getToyName().toLowerCase().contains(search));
        }

        String selectedCategory = categoryFilterCombo.getValue();
        if (selectedCategory != null && !selectedCategory.equals("All Categories")) {
            filteredToys.removeIf(toy ->
                    !toy.getCategoryName().equals(selectedCategory));
        }

        String stock = stockFilterCombo.getValue();
        if (stock != null) {
            switch (stock) {
                case "In Stock" ->
                        filteredToys.removeIf(toy -> toy.getStockQuantity() <= 5);
                case "Low Stock" ->
                        filteredToys.removeIf(toy -> toy.getStockQuantity() == 0 || toy.getStockQuantity() > 10);
                case "Out of Stock" ->
                        filteredToys.removeIf(toy -> toy.getStockQuantity() > 0);
            }
        }
    }

    private void displayToys() {
        toysTable.setItems(FXCollections.observableArrayList(filteredToys));
        resultsLabel.setText("Showing " + filteredToys.size() + " of " + allToys.size() + " toys");
    }

    // ---------------------- SEARCH + FILTER HANDLERS ----------------------

    @FXML
    private void handleSearch() {
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleFilter() {
        applyFilters();
        displayToys();
    }

    @FXML
    private void handleClearFilters() {
        searchField.clear();
        categoryFilterCombo.getSelectionModel().selectFirst();
        stockFilterCombo.getSelectionModel().selectFirst();
        applyFilters();
        displayToys();
    }

    // ---------------------- ADD / EDIT / DELETE ----------------------

    @FXML
    private void handleAddToy() {
        isEditMode = false;
        formTitleLabel.setText("Add New Toy");
        clearForm();
        showForm();
    }

    private void handleEditToy(Toy toy) {
        isEditMode = true;
        formTitleLabel.setText("Edit Toy");
        populateForm(toy);
        showForm();
    }

    private void handleDeleteToy(Toy toy) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Toy");
        confirm.setHeaderText("Delete " + toy.getToyName() + "?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {

            boolean success = toyService.deleteToy(toy.getToyId());

            if (success) {
                showAlert("Toy deleted successfully!", Alert.AlertType.INFORMATION);
                loadData();
            } else {
                showAlert("Failed to delete toy.", Alert.AlertType.ERROR);
            }
        }
    }

    // ---------------------- SAVE TOY ----------------------

    @FXML
    private void handleSaveToy() {
        hideFormMessage();

        if (!validateForm()) return;

        try {
            Toy toy = new Toy();
            BigDecimal newPrice = new BigDecimal(priceField.getText().trim());

            if (isEditMode) {
                toy.setToyId(Integer.parseInt(toyIdField.getText()));
            }

            toy.setToyName(toyNameField.getText().trim());
            toy.setDescription(descriptionArea.getText().trim());
            toy.setCategoryId(categoryCombo.getValue().getCategoryId());
            toy.setPrice(newPrice);
            toy.setStockQuantity(stockSpinner.getValue());
            toy.setImageUrl(imageUrlField.getText().trim().isEmpty()
                    ? "hero1.jpg"
                    : imageUrlField.getText().trim());

            boolean success;
            if (isEditMode) {
                // ✅ NEW: Handle price changes with audit trail
                Toy oldToy = toyService.getToyById(toy.getToyId());
                boolean priceChanged = oldToy != null && oldToy.getPrice().compareTo(newPrice) != 0;

                success = toyService.updateToy(toy);

                if (success && priceChanged) {
                    // Record price change in history
                    toyService.updateProductPrice(toy.getToyId(), newPrice, currentAdmin.getUserId());
                    System.out.println("✅ Price change recorded: " + oldToy.getPrice() + " → " + newPrice);
                }
            } else {
                int id = toyService.createToy(toy);
                success = id > 0;
            }

            if (success) {
                showFormMessage("Toy saved successfully!", true);
                loadData();

                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        javafx.application.Platform.runLater(this::handleCloseForm);
                    } catch (InterruptedException ignored) {}
                }).start();

            } else {
                showFormMessage("Failed to save toy. Try again.", false);
            }

        } catch (NumberFormatException e) {
            showFormMessage("Invalid price. Enter a valid number.", false);
        }
    }

    // ---------------------- VALIDATION ----------------------

    private boolean validateForm() {
        if (toyNameField.getText().trim().isEmpty()) {
            showFormMessage("Toy name is required", false);
            return false;
        }
        if (descriptionArea.getText().trim().isEmpty()) {
            showFormMessage("Description is required", false);
            return false;
        }
        if (categoryCombo.getValue() == null) {
            showFormMessage("Please select a category", false);
            return false;
        }
        if (priceField.getText().trim().isEmpty()) {
            showFormMessage("Price is required", false);
            return false;
        }

        try {
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                showFormMessage("Price cannot be negative", false);
                return false;
            }
        } catch (Exception e) {
            showFormMessage("Invalid price format", false);
            return false;
        }

        return true;
    }

    // ---------------------- POPULATE + CLEAR FORM ----------------------

    private void populateForm(Toy toy) {
        toyIdField.setText(String.valueOf(toy.getToyId()));
        toyNameField.setText(toy.getToyName());
        descriptionArea.setText(toy.getDescription());

        for (Category category : categoryCombo.getItems()) {
            if (category.getCategoryId() == toy.getCategoryId()) {
                categoryCombo.setValue(category);
                break;
            }
        }

        priceField.setText(toy.getPrice().toString());
        stockSpinner.getValueFactory().setValue(toy.getStockQuantity());
        imageUrlField.setText(toy.getImageUrl());
    }

    private void clearForm() {
        toyIdField.clear();
        toyNameField.clear();
        descriptionArea.clear();
        categoryCombo.setValue(null);
        priceField.clear();
        stockSpinner.getValueFactory().setValue(0);
        imageUrlField.clear();
        hideFormMessage();
    }

    private void showForm() {
        toyFormPanel.setVisible(true);
        toyFormPanel.setManaged(true);
    }

    @FXML
    private void handleCloseForm() {
        toyFormPanel.setVisible(false);
        toyFormPanel.setManaged(false);
        clearForm();
    }

    private void showFormMessage(String msg, boolean success) {
        formMessageLabel.setText(msg);
        formMessageLabel.getStyleClass().clear();
        formMessageLabel.getStyleClass().addAll("form-message",
                success ? "form-message-success" : "form-message-error");

        formMessageLabel.setVisible(true);
        formMessageLabel.setManaged(true);
    }

    private void hideFormMessage() {
        formMessageLabel.setVisible(false);
        formMessageLabel.setManaged(false);
    }

    // ---------------------- NAVIGATION ----------------------

    @FXML
    private void handleBackToDashboard() {
        SceneManager.getInstance().switchScene("admin_dashboard.fxml", "Admin Dashboard", currentAdmin);
    }

    @FXML
    private void handleLogout() {
        SceneManager.getInstance().logout();
    }

    // ---------------------- ALERT ----------------------

    private void showAlert(String msg, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Manage Toys");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
