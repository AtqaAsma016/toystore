package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.services.AuthService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the login page.
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService;

    public LoginController() {
        this.authService = new AuthService();
    }

    @FXML
    private void initialize() {
        // Add enter key listener to password field
        if (passwordField != null) {
            passwordField.setOnAction(event -> handleLogin());
        }
    }

    /**
     * Handles the login button action.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Clear previous error
        hideError();

        // Validate inputs
        if (username.isEmpty()) {
            showError("Please enter your username");
            return;
        }

        if (password.isEmpty()) {
            showError("Please enter your password");
            return;
        }

        // Attempt login
        User user = authService.login(username, password);

        if (user != null) {
            System.out.println("Login successful: " + user.getUsername() + " (" + user.getRole() + ")");

            // Redirect based on role
            if (user.isAdmin()) {
                SceneManager.getInstance().switchScene("admin_dashboard.fxml", "Admin Dashboard", user);
            } else {
                SceneManager.getInstance().switchScene("dashboard.fxml", "Wonderland Toy Store", user);
            }
        } else {
            String msg = authService.getLastError();
            if (msg == null || msg.isEmpty()) msg = "Invalid username or password";
            showError(msg);
        }
    }

    /**
     * Handles the register link action.
     */
    @FXML
    private void handleRegisterLink() {
        SceneManager.getInstance().switchScene("register.fxml", "Register - Wonderland Toy Store", null);
    }

    /**
     * Shows an error message.
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /**
     * Hides the error message.
     */
    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}