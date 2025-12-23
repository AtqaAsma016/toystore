package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.dao.CategoryDAO;
import com.example.wonderlandtoystore.models.Category;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the admin manage categories page.
 */
public class AdminManageCategoriesController {

    @FXML private Label adminLabel;
    @FXML private Label resultsLabel;

    // Table
    @FXML private TableView<Category> categoriesTable;
    @FXML private TableColumn<Category, String> idColumn;
    @FXML private TableColumn<Category, String> nameColumn;
    @FXML private TableColumn<Category, String> descriptionColumn;
    @FXML private TableColumn<Category, String> toyCountColumn;
    @FXML private TableColumn<Category, String> createdColumn;
    @FXML private TableColumn<Category, Void> actionsColumn;

    // Form
    @FXML private Label formTitleLabel;
    @FXML private TextField categoryIdField;
    @FXML private TextField categoryNameField;
    @FXML private TextArea descriptionArea;
    @FXML private Label formMessageLabel;
    @FXML private Button saveButton;

    private final CategoryDAO categoryDAO;
    private User currentAdmin;
    private boolean isEditMode = false;

    public AdminManageCategoriesController() {
        this.categoryDAO = new CategoryDAO();
    }

    @FXML
    private void initialize() {
        currentAdmin = SceneManager.getInstance().getCurrentUser();

        if (currentAdmin != null && currentAdmin.isAdmin()) {
            adminLabel.setText(currentAdmin.getFullName());
            setupTable();
            loadCategories();
        } else {
            showAlert("Unauthorized access", Alert.AlertType.ERROR);
            SceneManager.getInstance().logout();
        }
    }

    /**
     * Sets up table columns.
     */
    private void setupTable() {
        idColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getCategoryId())));

        nameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCategoryName()));

        descriptionColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDescription()));

        toyCountColumn.setCellValueFactory(cellData -> {
            int count = categoryDAO.getToyCount(cellData.getValue().getCategoryId());
            return new SimpleStringProperty(String.valueOf(count));
        });

        createdColumn.setCellValueFactory(cellData -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            return new SimpleStringProperty(cellData.getValue().getCreatedAt().format(formatter));
        });

        // Actions column
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox buttons = new HBox(5, editButton, deleteButton);

            {
                editButton.getStyleClass().add("table-btn-edit");
                deleteButton.getStyleClass().add("table-btn-delete");
                buttons.setAlignment(Pos.CENTER);

                editButton.setOnAction(event -> {
                    Category category = getTableView().getItems().get(getIndex());
                    handleEditCategory(category);
                });

                deleteButton.setOnAction(event -> {
                    Category category = getTableView().getItems().get(getIndex());
                    handleDeleteCategory(category);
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
     * Loads categories from database.
     */
    private void loadCategories() {
        List<Category> categories = categoryDAO.getAllCategories();
        categoriesTable.setItems(FXCollections.observableArrayList(categories));
        resultsLabel.setText(categories.size() + " categories");
    }

    /**
     * Handles add new category.
     */
    @FXML
    private void handleAddCategory() {
        isEditMode = false;
        formTitleLabel.setText("Add New Category");
        handleClearForm();
    }

    /**
     * Handles edit category.
     */
    private void handleEditCategory(Category category) {
        isEditMode = true;
        formTitleLabel.setText("Edit Category");
        populateForm(category);
    }

    /**
     * Handles delete category.
     */
    private void handleDeleteCategory(Category category) {
        // Check if category has toys
        int toyCount = categoryDAO.getToyCount(category.getCategoryId());

        if (toyCount > 0) {
            showAlert("Cannot delete category with " + toyCount + " products. " +
                    "Please move or delete the products first.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Category");
        confirmation.setHeaderText("Delete " + category.getCategoryName() + "?");
        confirmation.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = categoryDAO.deleteCategory(category.getCategoryId());

            if (success) {
                showAlert("Category deleted successfully!", Alert.AlertType.INFORMATION);
                loadCategories();
                handleClearForm();
            } else {
                showAlert("Failed to delete category", Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Handles save category.
     */
    @FXML
    private void handleSaveCategory() {
        hideFormMessage();

        if (!validateForm()) {
            return;
        }

        Category category = new Category();

        if (isEditMode) {
            category.setCategoryId(Integer.parseInt(categoryIdField.getText()));
        }

        category.setCategoryName(categoryNameField.getText().trim());
        category.setDescription(descriptionArea.getText().trim());

        boolean success;
        if (isEditMode) {
            success = categoryDAO.updateCategory(category);
        } else {
            // Check if category name already exists
            if (categoryDAO.categoryExists(category.getCategoryName())) {
                showFormMessage("Category name already exists", false);
                return;
            }
            int categoryId = categoryDAO.createCategory(category);
            success = categoryId > 0;
        }

        if (success) {
            showFormMessage("Category saved successfully!", true);
            loadCategories();

            // Clear form after 1.5 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(this::handleClearForm);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            showFormMessage("Failed to save category", false);
        }
    }

    /**
     * Validates the form.
     */
    private boolean validateForm() {
        if (categoryNameField.getText().trim().isEmpty()) {
            showFormMessage("Category name is required", false);
            return false;
        }

        if (categoryNameField.getText().trim().length() < 3) {
            showFormMessage("Category name must be at least 3 characters", false);
            return false;
        }

        if (descriptionArea.getText().trim().isEmpty()) {
            showFormMessage("Description is required", false);
            return false;
        }

        return true;
    }

    /**
     * Populates form with category data.
     */
    private void populateForm(Category category) {
        categoryIdField.setText(String.valueOf(category.getCategoryId()));
        categoryNameField.setText(category.getCategoryName());
        descriptionArea.setText(category.getDescription());
    }

    /**
     * Clears the form.
     */
    @FXML
    private void handleClearForm() {
        isEditMode = false;
        formTitleLabel.setText("Add New Category");
        categoryIdField.clear();
        categoryNameField.clear();
        descriptionArea.clear();
        hideFormMessage();
    }

    /**
     * Shows form message.
     */
    private void showFormMessage(String message, boolean isSuccess) {
        formMessageLabel.setText(message);
        formMessageLabel.getStyleClass().clear();
        formMessageLabel.getStyleClass().addAll("form-message",
                isSuccess ? "form-message-success" : "form-message-error");
        formMessageLabel.setVisible(true);
        formMessageLabel.setManaged(true);
    }

    /**
     * Hides form message.
     */
    private void hideFormMessage() {
        formMessageLabel.setVisible(false);
        formMessageLabel.setManaged(false);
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
        alert.setTitle("Manage Categories");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}