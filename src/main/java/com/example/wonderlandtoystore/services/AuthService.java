package com.example.wonderlandtoystore.services;

import com.example.wonderlandtoystore.dao.UserDAO;
import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.models.User.UserRole;
import com.example.wonderlandtoystore.utils.PasswordUtil;

/**
 * Authentication service for user registration and login.
 */
public class AuthService {
    private final UserDAO userDAO;
    private String lastError = null;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public String getLastError() {
        return lastError;
    }

    private void setLastError(String message) {
        this.lastError = message;
        System.err.println(message);
    }

    /**
     * Registers a new user.
     *
     * @param username the username
     * @param email    the email
     * @param password the plain text password
     * @param fullName the full name
     * @param role     the user role
     * @return User object if registration successful, null otherwise
     */
    public User register(String username, String email, String password, String fullName, UserRole role) {
        // Reset last error
        setLastError(null);

        // Validate inputs
        if (!validateRegistrationInputs(username, email, password, fullName)) {
            setLastError("Registration failed: Invalid input(s)");
            return null;
        }

        // Check if username already exists
        if (userDAO.usernameExists(username)) {
            setLastError("Registration failed: Username already exists");
            return null;
        }

        // Check if email already exists
        if (userDAO.emailExists(email)) {
            setLastError("Registration failed: Email already exists");
            return null;
        }

        // Validate password strength
        if (!PasswordUtil.isValidPassword(password)) {
            setLastError("Registration failed: Password does not meet requirements (min 8 chars, letters and numbers)");
            return null;
        }

        // Hash password
        String passwordHash;
        try {
            passwordHash = PasswordUtil.hashPassword(password);
        } catch (IllegalArgumentException e) {
            setLastError("Registration failed: " + e.getMessage());
            return null;
        } catch (Exception e) {
            setLastError("Registration failed: Error hashing password: " + e.getMessage());
            e.printStackTrace();
            return null;
        }

        // Create user object
        User user = new User(username, email, passwordHash, fullName, role);

        // Register user
        int userId = userDAO.register(user);
        if (userId > 0) {
            System.out.println("User registered successfully: " + username);
            return userDAO.findById(userId);
        }

        setLastError("Registration failed: Database error while creating user.");
        return null;
    }

    /**
     * Authenticates a user with username and password.
     *
     * @param username the username
     * @param password the plain text password
     * @return User object if authentication successful, null otherwise
     */
    public User login(String username, String password) {
        setLastError(null);

        // Validate inputs
        if (username == null || username.trim().isEmpty()) {
            setLastError("Login failed: Username is required");
            return null;
        }

        if (password == null || password.trim().isEmpty()) {
            setLastError("Login failed: Password is required");
            return null;
        }

        // Find user by username
        User user = userDAO.findByUsername(username.trim());

        if (user == null) {
            setLastError("Login failed: User not found");
            return null;
        }

        // Verify password
        try {
            if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                System.out.println("Login successful: " + username);
                return user;
            } else {
                setLastError("Login failed: Invalid password");
                return null;
            }
        } catch (Exception e) {
            setLastError("Login failed: Error verifying password: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Authenticates a user with email and password.
     *
     * @param email    the email
     * @param password the plain text password
     * @return User object if authentication successful, null otherwise
     */
    public User loginWithEmail(String email, String password) {
        setLastError(null);

        // Validate inputs
        if (email == null || email.trim().isEmpty()) {
            setLastError("Login failed: Email is required");
            return null;
        }

        if (password == null || password.trim().isEmpty()) {
            setLastError("Login failed: Password is required");
            return null;
        }

        // Find user by email
        User user = userDAO.findByEmail(email.trim());

        if (user == null) {
            setLastError("Login failed: User not found");
            return null;
        }

        // Verify password
        try {
            if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                System.out.println("Login successful: " + email);
                return user;
            } else {
                setLastError("Login failed: Invalid password");
                return null;
            }
        } catch (Exception e) {
            setLastError("Login failed: Error verifying password: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Changes a user's password.
     *
     * @param userId      the user ID
     * @param oldPassword the current password
     * @param newPassword the new password
     * @return true if password change successful, false otherwise
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        setLastError(null);

        // Get user
        User user = userDAO.findById(userId);
        if (user == null) {
            setLastError("Password change failed: User not found");
            return false;
        }

        // Verify old password
        if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            setLastError("Password change failed: Current password is incorrect");
            return false;
        }

        // Validate new password
        if (!PasswordUtil.isValidPassword(newPassword)) {
            setLastError("Password change failed: New password does not meet requirements");
            return false;
        }

        // Hash new password
        String newPasswordHash = PasswordUtil.hashPassword(newPassword);

        // Update password
        boolean ok = userDAO.updatePassword(userId, newPasswordHash);
        if (!ok) setLastError("Password change failed: Database error while updating password");
        return ok;
    }

    /**
     * Validates registration inputs.
     */
    private boolean validateRegistrationInputs(String username, String email, String password, String fullName) {
        if (username == null || username.trim().isEmpty()) {
            setLastError("Registration failed: Username is required");
            return false;
        }

        if (username.length() < 3 || username.length() > 50) {
            setLastError("Registration failed: Username must be 3-50 characters");
            return false;
        }

        if (email == null || email.trim().isEmpty()) {
            setLastError("Registration failed: Email is required");
            return false;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            setLastError("Registration failed: Invalid email format");
            return false;
        }

        if (password == null || password.isEmpty()) {
            setLastError("Registration failed: Password is required");
            return false;
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            setLastError("Registration failed: Full name is required");
            return false;
        }

        return true;
    }

    /**
     * Gets the password strength description.
     *
     * @param password the password to evaluate
     * @return strength description
     */
    public String getPasswordStrength(String password) {
        return PasswordUtil.getPasswordStrength(password);
    }
}