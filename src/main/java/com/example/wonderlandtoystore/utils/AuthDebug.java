package com.example.wonderlandtoystore.utils;

import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.models.User.UserRole;
import com.example.wonderlandtoystore.services.AuthService;

/**
 * Small helper to test registration and login flows.
 * Run from IDE or with: mvn -q exec:java -Dexec.mainClass="com.example.wonderlandtoystore.utils.AuthDebug"
 */
public class AuthDebug {
    public static void main(String[] args) {
        Database db = Database.getInstance();
        System.out.println("Testing DB connection...");
        boolean ok = db.testConnection();
        System.out.println("DB connection: " + ok);
        if (!ok) {
            System.err.println("Database is not reachable. Check DB_URL, user and password in Database.java");
            return;
        }

        AuthService auth = new AuthService();

        // Test data - ensure these values are appropriate for your DB
        String username = "test_user_" + System.currentTimeMillis() % 10000;
        String email = username + "@example.com";
        String password = "customer123"; // meets min requirements
        String fullName = "Test User";

        System.out.println("Attempting to register user: " + username + ", email: " + email);
        User created = auth.register(username, email, password, fullName, UserRole.CUSTOMER);
        if (created != null) {
            System.out.println("Registration succeeded: " + created.getUsername() + " (id=" + created.getUserId() + ")");
        } else {
            System.err.println("Registration failed: " + auth.getLastError());
        }

        System.out.println("Attempting login for username: " + username);
        User loggedIn = auth.login(username, password);
        if (loggedIn != null) {
            System.out.println("Login succeeded for: " + loggedIn.getUsername() + " role=" + loggedIn.getRole());
        } else {
            System.err.println("Login failed: " + auth.getLastError());
        }

        // Try login with known admin (from sample data)
        System.out.println("Attempting login for admin: admin");
        User admin = auth.login("admin", "admin123");
        if (admin != null) {
            System.out.println("Admin login succeeded: " + admin.getUsername());
        } else {
            System.err.println("Admin login failed: " + auth.getLastError());
        }
    }
}
