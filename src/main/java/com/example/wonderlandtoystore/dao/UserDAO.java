package com.example.wonderlandtoystore.dao;

import com.example.wonderlandtoystore.models.User;
import com.example.wonderlandtoystore.models.User.UserRole;
import com.example.wonderlandtoystore.utils.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User operations.
 */
public class UserDAO {

    /**
     * Registers a new user in the database.
     *
     * @param user User object with username, email, passwordHash, fullName, and role
     * @return the generated user ID, or -1 if registration failed
     */
    public int register(User user) {
        String sql = "INSERT INTO users (username, email, password_hash, full_name, role) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPasswordHash());
            pstmt.setString(4, user.getFullName());
            pstmt.setString(5, user.getRole().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int userId = generatedKeys.getInt(1);
                        user.setUserId(userId);
                        System.out.println("User registered successfully with ID: " + userId);
                        return userId;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Authenticates a user by username.
     *
     * @param username the username to authenticate
     * @return User object if found, null otherwise
     */
    public User findByUsername(String username) {
        String sql = "SELECT user_id, username, email, password_hash, full_name, role, created_at " +
                "FROM users WHERE username = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by username: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Finds a user by email.
     *
     * @param email the email to search for
     * @return User object if found, null otherwise
     */
    public User findByEmail(String email) {
        String sql = "SELECT user_id, username, email, password_hash, full_name, role, created_at " +
                "FROM users WHERE email = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by email: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Finds a user by ID.
     *
     * @param userId the user ID to search for
     * @return User object if found, null otherwise
     */
    public User findById(int userId) {
        String sql = "SELECT user_id, username, email, password_hash, full_name, role, created_at " +
                "FROM users WHERE user_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by ID: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Gets all users (admin function).
     *
     * @return List of all users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, email, password_hash, full_name, role, created_at " +
                "FROM users ORDER BY created_at DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Gets all customers (excludes admins).
     *
     * @return List of customer users
     */
    public List<User> getAllCustomers() {
        List<User> customers = new ArrayList<>();
        String sql = "SELECT user_id, username, email, password_hash, full_name, role, created_at " +
                "FROM users WHERE role = 'CUSTOMER' ORDER BY created_at DESC";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                customers.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all customers: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return customers;
    }

    /**
     * Updates user information.
     *
     * @param user User object with updated information
     * @return true if update was successful, false otherwise
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET email = ?, full_name = ?, role = ? WHERE user_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getEmail());
            pstmt.setString(2, user.getFullName());
            pstmt.setString(3, user.getRole().name());
            pstmt.setInt(4, user.getUserId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates user password.
     *
     * @param userId      the user ID
     * @param newPasswordHash the new password hash
     * @return true if update was successful, false otherwise
     */
    public boolean updatePassword(int userId, String newPasswordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Checks if username already exists.
     *
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking username existence: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Checks if email already exists.
     *
     * @param email the email to check
     * @return true if email exists, false otherwise
     */
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Helper method to extract User object from ResultSet.
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    }
}

