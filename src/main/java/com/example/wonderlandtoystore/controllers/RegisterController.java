package com.example.wonderlandtoystore.controllers;

import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.models.User.UserRole;
import com.example.wonderlandtoystore.services.AuthService;
import com.example.wonderlandtoystore.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the registration page.
 */
public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;
    @FXML private Label passwordStrengthLabel;

    private final AuthService authService;

    public RegisterController() {
        this.authService = new AuthService();
    }

    @FXML
    private void initialize() {
        // Add password strength indicator
        if (passwordField != null) {
            passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
                updatePasswordStrength(newVal);
            });
        }

        // Add enter key listener to confirm password field
        if (confirmPasswordField != null) {
            confirmPasswordField.setOnAction(event -> handleRegister());
        }
    }

    /**
     * Handles the register button action.
     */
    @FXML
    private void handleRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Clear previous message
        hideMessage();

        // Validate inputs
        if (fullName.isEmpty()) {
            showError("Please enter your full name");
            return;
        }

        if (username.isEmpty()) {
            showError("Please enter a username");
            return;
        }

        if (username.length() < 3) {
            showError("Username must be at least 3 characters");
            return;
        }

        if (email.isEmpty()) {
            showError("Please enter your email");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Please enter a valid email address");
            return;
        }

        if (password.isEmpty()) {
            showError("Please enter a password");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match");
            return;
        }

        // Attempt registration
        User user = authService.register(username, email, password, fullName, UserRole.CUSTOMER);

        if (user != null) {
            showSuccess("Registration successful! Redirecting to login...");

            // Redirect to login after 2 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(() -> {
                        SceneManager.getInstance().switchScene("login.fxml", "Login - Wonderland Toy Store", null);
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            String err = authService.getLastError();
            if (err == null || err.isEmpty()) err = "Registration failed. Username or email may already exist.";
            showError(err);
        }
    }

    /**
     * Handles the login link action.
     */
    @FXML
    private void handleLoginLink() {
        SceneManager.getInstance().switchScene("login.fxml", "Login - Wonderland Toy Store", null);
    }

    /**
     * Updates password strength indicator.
     */
    private void updatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            passwordStrengthLabel.setText("Password must be at least 8 characters with letters and numbers");
            passwordStrengthLabel.setStyle("-fx-text-fill: #999;");
            return;
        }

        String strength = authService.getPasswordStrength(password);
        passwordStrengthLabel.setText("Password strength: " + strength);

        switch (strength) {
            case "Weak" -> passwordStrengthLabel.setStyle("-fx-text-fill: #e74c3c;");
            case "Medium" -> passwordStrengthLabel.setStyle("-fx-text-fill: #f39c12;");
            case "Strong", "Very Strong" -> passwordStrengthLabel.setStyle("-fx-text-fill: #27ae60;");
            default -> passwordStrengthLabel.setStyle("-fx-text-fill: #999;");
        }
    }

    /**
     * Shows an error message.
     */
    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-background-color: #ffeaea;");
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    /**
     * Shows a success message.
     */
    private void showSuccess(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-background-color: #eafff0;");
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    /**
     * Hides the message.
     */
    private void hideMessage() {
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }
}