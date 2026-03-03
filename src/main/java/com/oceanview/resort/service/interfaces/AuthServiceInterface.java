package com.oceanview.resort.service.interfaces;

import com.oceanview.resort.model.User;

/**
 * Authentication Service Interface
 * Defines contract for authentication operations
 */
public interface AuthServiceInterface {

    /**
     * Authenticate user with username and password
     *
     * @param username The username
     * @param plainPassword The plain text password
     * @return User object if authentication successful, null otherwise
     */
    User login(String username, String plainPassword);

    /**
     * Log out current user
     *
     * @param userId The user ID to log out
     * @return true if successful
     */
    boolean logout(int userId);

    /**
     * Validate if password meets strength requirements
     *
     * @param password The password to validate
     * @return true if password is strong enough
     */
    boolean isPasswordStrong(String password);

    /**
     * Create a new user account
     *
     * @param user The user to create
     * @param plainPassword The plain text password
     * @return true if creation successful, false otherwise
     */
    boolean createUser(User user, String plainPassword);

    /**
     * Change user password
     *
     * @param userId The user ID
     * @param oldPassword The old password
     * @param newPassword The new password
     * @return true if password changed successfully
     */
    boolean changePassword(int userId, String oldPassword, String newPassword);

    /**
     * Check if username exists
     *
     * @param username The username to check
     * @return true if username exists
     */
    boolean usernameExists(String username);
}
