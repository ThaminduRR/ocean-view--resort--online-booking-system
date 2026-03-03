package com.oceanview.resort.dao.interfaces;

import com.oceanview.resort.model.User;

/**
 * User DAO Interface
 * Defines contract for user data access operations
 *
 * DESIGN PATTERN: Data Access Object (DAO)
 * Separates data access logic from business logic
 */
public interface UserDAOInterface {

    /**
     * Find user by username
     *
     * @param username The username to search for
     * @return User object if found, null otherwise
     */
    User findByUsername(String username);

    /**
     * Find user by user ID
     *
     * @param userId The user ID to search for
     * @return User object if found, null otherwise
     */
    User findById(int userId);

    /**
     * Validate user login credentials
     *
     * @param username The username
     * @param passwordHash The hashed password
     * @return User object if credentials valid, null otherwise
     */
    User validateLogin(String username, String passwordHash);

    /**
     * Create new user
     *
     * @param user The user to create
     * @return true if successful, false otherwise
     */
    boolean save(User user);

    /**
     * Update user
     *
     * @param user The user to update
     * @return true if successful, false otherwise
     */
    boolean update(User user);

    /**
     * Update user last login timestamp
     *
     * @param userId The user ID
     * @return true if successful, false otherwise
     */
    boolean updateLastLogin(int userId);

    /**
     * Change user password
     *
     * @param userId The user ID
     * @param newPasswordHash The new password hash
     * @return true if successful, false otherwise
     */
    boolean changePassword(int userId, String newPasswordHash);

    /**
     * Delete user
     *
     * @param userId The user ID to delete
     * @return true if successful, false otherwise
     */
    boolean delete(int userId);

    /**
     * Check if username exists
     *
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    boolean usernameExists(String username);

    /**
     * Get all users
     *
     * @return List of all users
     */
    java.util.List<User> findAll();

    /**
     * Get users by role
     *
     * @param role The user role
     * @return List of users with specified role
     */
    java.util.List<User> findByRole(User.Role role);
}
