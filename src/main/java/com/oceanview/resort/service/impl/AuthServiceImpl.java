package com.oceanview.resort.service.impl;

import com.oceanview.resort.factory.DAOFactory;
import com.oceanview.resort.model.User;
import com.oceanview.resort.service.interfaces.AuthServiceInterface;
import com.oceanview.resort.util.PasswordUtil;

/**
 * Authentication Service Implementation
 * Implements business logic for user authentication
 */
public class AuthServiceImpl implements AuthServiceInterface {

    private final DAOFactory daoFactory;

    public AuthServiceImpl() {
        this.daoFactory = DAOFactory.getInstance();
    }

    public AuthServiceImpl(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    @Override
    public User login(String username, String plainPassword) {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        if (plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }

        // For BCrypt, we need to:
        // 1. Get the user by username first (to retrieve the stored hash)
        // 2. Then verify the plain password against the stored hash
        User user = daoFactory.getUserDAO().findByUsername(username.trim());

        if (user == null) {
            return null;
        }

        // Check if user is active
        if (!user.isActive()) {
            return null;
        }

        // Verify the password using BCrypt
        // BCrypt.verifyPassword() will extract the salt from the stored hash and verify
        if (!PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            return null;
        }

        // Update last login timestamp
        daoFactory.getUserDAO().updateLastLogin(user.getUserId());

        return user;
    }

    @Override
    public boolean logout(int userId) {
        // In a stateless token-based system, we might invalidate the token
        // For session-based auth, we just need to invalidate the session
        // This is handled by SessionUtil.logout()
        return true;
    }

    @Override
    public boolean isPasswordStrong(String password) {
        return PasswordUtil.isPasswordStrong(password);
    }

    @Override
    public boolean createUser(User user, String plainPassword) {
        if (user == null || plainPassword == null) {
            return false;
        }

        // Validate username format
        if (!user.getUsername().matches("^[A-Za-z0-9_]{3,20}$")) {
            return false;
        }

        // Check if username already exists
        if (usernameExists(user.getUsername())) {
            return false;
        }

        // Validate password strength
        if (!isPasswordStrong(plainPassword)) {
            return false;
        }

        // Hash the password using BCrypt
        String passwordHash = PasswordUtil.hashPassword(plainPassword);

        user.setPasswordHash(passwordHash);

        // Save user
        return daoFactory.getUserDAO().save(user);
    }

    @Override
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.isEmpty()) {
            return false;
        }

        // Validate new password strength
        if (!isPasswordStrong(newPassword)) {
            return false;
        }

        // Get user
        User user = daoFactory.getUserDAO().findById(userId);
        if (user == null) {
            return false;
        }

        // Verify old password
        if (oldPassword != null && !PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            return false;
        }

        // Hash new password using BCrypt
        String newPasswordHash = PasswordUtil.hashPassword(newPassword);

        // Update password
        return daoFactory.getUserDAO().changePassword(userId, newPasswordHash);
    }

    @Override
    public boolean usernameExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return daoFactory.getUserDAO().usernameExists(username.trim());
    }
}
