//
//package com.example.wonderlandtoystore.utils;
//
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.SQLException;
//
///**
// * Utility class for establishing a connection to the MySQL database.
// * NOTE: Replace the USER and PASSWORD with your actual MySQL Workbench credentials.
// */
//public class Database {
//
//    // 1. Connection URL: Points to the database schema created in Workbench
//    private static final String URL = "jdbc:mysql://127.0.0.1:3306/wonderland_toystore";
//
//    // 2. MySQL Credentials (***CRITICAL: CHANGE THIS PASSWORD***)
//    private static final String USER = "root";
//    private static final String PASSWORD = "admin"; // <-- Replace this with your actual root password
//
//    /**
//     * Attempts to establish a connection to the database.
//     * @return A valid Connection object if successful.
//     * @throws SQLException if the connection fails (wrong password, server down, driver missing).
//     */
//    public static Connection getConnection() throws SQLException {
//        try {
//            // Explicitly loads the MySQL JDBC Driver class
//            Class.forName("com.mysql.cj.jdbc.Driver");
//        } catch (ClassNotFoundException e) {
//            // This error means the mysql-connector JAR is not properly linked in IntelliJ's project structure.
//            System.err.println("MySQL JDBC Driver not found. Please re-check Project Structure -> Modules -> Dependencies.");
//            throw new SQLException("Failed to load MySQL JDBC driver.", e);
//        }
//
//        // Establishes the connection using the URL, username, and password
//        return DriverManager.getConnection(URL, USER, PASSWORD);
//    }
//}

package com.example.wonderlandtoystore.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Database utility class using HikariCP connection pooling.
 * Implements Singleton pattern for efficient connection management.
 */
public class Database {
    private static Database instance;
    private HikariDataSource dataSource;

    // Database configuration
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/wonderland_toystore";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "admin";  // Update with your MySQL password
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Private constructor to prevent instantiation.
     * Initializes HikariCP connection pool.
     */
    private Database() {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(DB_URL);
            config.setUsername(DB_USER);
            config.setPassword(DB_PASSWORD);
            config.setDriverClassName(DB_DRIVER);

            // Connection pool settings
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);  // 30 seconds
            config.setIdleTimeout(600000);       // 10 minutes
            config.setMaxLifetime(1800000);      // 30 minutes

            // Performance settings
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            dataSource = new HikariDataSource(config);
            System.out.println("Database connection pool initialized successfully.");
        } catch (Exception e) {
            System.err.println("Failed to initialize database connection pool: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gets the singleton instance of Database.
     *
     * @return Database instance
     */
    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    /**
     * Gets a connection from the pool.
     *
     * @return Connection object
     * @throws SQLException if connection cannot be obtained
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource is not initialized");
        }
        return dataSource.getConnection();
    }

    /**
     * Tests the database connection.
     *
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Closes the connection pool.
     * Should be called when application shuts down.
     */
    public void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Database connection pool closed.");
        }
    }

    /**
     * Gets pool statistics for monitoring.
     *
     * @return String containing pool statistics
     */
    public String getPoolStats() {
        if (dataSource == null) {
            return "DataSource not initialized";
        }
        return String.format("Active: %d, Idle: %d, Total: %d, Waiting: %d",
                dataSource.getHikariPoolMXBean().getActiveConnections(),
                dataSource.getHikariPoolMXBean().getIdleConnections(),
                dataSource.getHikariPoolMXBean().getTotalConnections(),
                dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
    }
}