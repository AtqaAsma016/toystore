package com.example.wonderlandtoystore.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Utility class for password hashing and verification using BCrypt.
 */
public class PasswordUtil {

    private static final int WORK_FACTOR = 12;

    /**
     * Hashes a plain text password using BCrypt.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return BCrypt.withDefaults().hashToString(WORK_FACTOR, plainPassword.toCharArray());
    }

    /**
     * Verifies a plain text password against a hashed password.
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
            return result.verified;
        } catch (Exception e) {
            System.err.println("Invalid password hash format: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a password meets minimum security requirements.
     */
    public static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        return password.length() >= 8 &&
                password.matches(".*[a-zA-Z].*") &&
                password.matches(".*\\d.*");
    }

    /**
     * Gets password strength description.
     */
    public static String getPasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            return "Weak: Password must be at least 8 characters";
        }

        int strength = 0;
        if (password.length() >= 12) strength++;
        if (password.matches(".*[a-z].*")) strength++;
        if (password.matches(".*[A-Z].*")) strength++;
        if (password.matches(".*\\d.*")) strength++;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) strength++;

        return switch (strength) {
            case 0, 1, 2 -> "Weak";
            case 3 -> "Medium";
            case 4 -> "Strong";
            default -> "Very Strong";
        };
    }
}