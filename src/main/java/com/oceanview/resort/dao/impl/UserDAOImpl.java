package com.oceanview.resort.dao.impl;

import com.oceanview.resort.config.DBConnection;
import com.oceanview.resort.dao.interfaces.UserDAOInterface;
import com.oceanview.resort.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * User DAO Implementation
 * Implements data access operations for User entity
 *
 * DESIGN PATTERN: DAO Implementation
 * Provides JDBC implementation for User data access
 */
public class UserDAOImpl implements UserDAOInterface {

    // SQL Queries
    private static final String FIND_BY_USERNAME =
        "SELECT user_id, username, password_hash, role, full_name, email, created_at, last_login, is_active " +
        "FROM users WHERE username = ?";

    private static final String FIND_BY_ID =
        "SELECT user_id, username, password_hash, role, full_name, email, created_at, last_login, is_active " +
        "FROM users WHERE user_id = ?";

    private static final String VALIDATE_LOGIN =
        "SELECT user_id, username, password_hash, role, full_name, email, created_at, last_login, is_active " +
        "FROM users WHERE username = ? AND password_hash = ? AND is_active = 1";

    private static final String INSERT_USER =
        "INSERT INTO users (username, password_hash, role, full_name, email) VALUES (?, ?, ?, ?, ?)";

    private static final String UPDATE_USER =
        "UPDATE users SET full_name = ?, email = ?, role = ?, is_active = ? WHERE user_id = ?";

    private static final String UPDATE_LAST_LOGIN =
        "UPDATE users SET last_login = NOW() WHERE user_id = ?";

    private static final String CHANGE_PASSWORD =
        "UPDATE users SET password_hash = ? WHERE user_id = ?";

    private static final String DELETE_USER =
        "DELETE FROM users WHERE user_id = ?";

    private static final String USERNAME_EXISTS =
        "SELECT COUNT(*) FROM users WHERE username = ?";

    private static final String FIND_ALL =
        "SELECT user_id, username, password_hash, role, full_name, email, created_at, last_login, is_active " +
        "FROM users ORDER BY created_at DESC";

    private static final String FIND_BY_ROLE =
        "SELECT user_id, username, password_hash, role, full_name, email, created_at, last_login, is_active " +
        "FROM users WHERE role = ? ORDER BY full_name ASC";

    /**
     * Map ResultSet to User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRoleFromString(rs.getString("role"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        user.setActive(rs.getBoolean("is_active"));
        return user;
    }

    @Override
    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_USERNAME)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by username: " + e.getMessage());
        }
        return null;
    }

    @Override
    public User findById(int userId) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding user by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public User validateLogin(String username, String passwordHash) {
        if (username == null || passwordHash == null) {
            return null;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(VALIDATE_LOGIN)) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    // Update last login
                    updateLastLogin(user.getUserId());
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating login: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean save(User user) {
        if (user == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().toString());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getEmail());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getInt(1));
                    }
                }
                conn.commit();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving user: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean update(User user) {
        if (user == null || user.getUserId() <= 0) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_USER)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole().toString());
            ps.setBoolean(4, user.isActive());
            ps.setInt(5, user.getUserId());

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean updateLastLogin(int userId) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_LAST_LOGIN)) {

            ps.setInt(1, userId);
            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean changePassword(int userId, String newPasswordHash) {
        try (Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(CHANGE_PASSWORD)) {

            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error changing password: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int userId) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_USER)) {

            ps.setInt(1, userId);
            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean usernameExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(USERNAME_EXISTS)) {

            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking username existence: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all users: " + e.getMessage());
        }
        return users;
    }

    @Override
    public List<User> findByRole(User.Role role) {
        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ROLE)) {

            ps.setString(1, role.toString());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding users by role: " + e.getMessage());
        }
        return users;
    }
}
