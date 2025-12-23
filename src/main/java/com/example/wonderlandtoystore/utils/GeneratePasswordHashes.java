package com.example.wonderlandtoystore.utils;

/**
 * Utility to generate BCrypt password hashes for sample data.
 * Run this class to generate hashes, then update sample_data.sql.
 */
public class GeneratePasswordHashes {
    public static void main(String[] args) {
        System.out.println("=== Password Hash Generator ===\n");

        // Generate hash for admin password: admin123
        String adminPassword = "admin123";
        String adminHash = PasswordUtil.hashPassword(adminPassword);
        System.out.println("Admin Password: " + adminPassword);
        System.out.println("Admin Hash: " + adminHash);
        System.out.println();

        // Generate hash for customer password: customer123
        String customerPassword = "customer123";
        String customerHash = PasswordUtil.hashPassword(customerPassword);
        System.out.println("Customer Password: " + customerPassword);
        System.out.println("Customer Hash: " + customerHash);
        System.out.println();

        // Verify the hashes work
        System.out.println("=== Verification ===");
        System.out.println("Admin verification: " +
                PasswordUtil.verifyPassword(adminPassword, adminHash));
        System.out.println("Customer verification: " +
                PasswordUtil.verifyPassword(customerPassword, customerHash));

        System.out.println("\n=== Password Strength ===");
        System.out.println("admin123: " + PasswordUtil.getPasswordStrength(adminPassword));
        System.out.println("customer123: " + PasswordUtil.getPasswordStrength(customerPassword));
    }
}