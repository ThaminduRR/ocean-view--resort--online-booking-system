package com.oceanview.resort.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database Connection Class
 * Implements Singleton Pattern for database connection management
 *
 * DESIGN PATTERN: Singleton
 * Ensures only one instance of database connection exists
 */
public class DBConnection {

    // Database configuration
    private static final String URL = "jdbc:mysql://localhost:3306/ocean_view_resort";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Singleton instance
    private static DBConnection instance;
    private Connection connection;

    // Database driver
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Private constructor to prevent instantiation
     */
    private DBConnection() {
        try {
            // Load MySQL JDBC driver
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    /**
     * Get singleton instance of DBConnection
     * Thread-safe implementation
     *
     * @return DBConnection instance
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Get database connection
     * Creates new connection if none exists or current one is closed
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                connection.setAutoCommit(false); // Enable transaction management
            } catch (SQLException e) {
                throw new SQLException("Failed to connect to database: " + e.getMessage(), e);
            }
        }
        return connection;
    }

    /**
     * Close database connection
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    /**
     * Test database connection
     *
     * @return true if connection successful, false otherwise
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed() && conn.isValid(5);
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Execute a simple query to test connection
     *
     * @return true if query executed successfully
     */
    public boolean testQuery() {
        try {
            Connection conn = getConnection();
            Statement stmt = conn.createStatement();
            stmt.execute("SELECT 1");
            stmt.close();
            return true;
        } catch (SQLException e) {
            System.err.println("Query test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get connection URL
     *
     * @return Database URL
     */
    public static String getUrl() {
        return URL;
    }

    /**
     * Get connection username
     *
     * @return Database username
     */
    public static String getUser() {
        return USER;
    }

    /**
     * Reset connection (force close)
     * Useful for handling stale connections
     */
    public void reset() {
        closeConnection();
        connection = null;
    }
}
