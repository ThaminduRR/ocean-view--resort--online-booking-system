package com.oceanview.resort.model;

import java.sql.Timestamp;

/**
 * User Model Class
 * Represents a user in the system (Admin, Receptionist, Manager)
 */
public class User {

    // User Roles
    public enum Role {
        ADMIN,
        RECEPTIONIST,
        MANAGER
    }

    private int userId;
    private String username;
    private String passwordHash;
    private Role role;
    private String fullName;
    private String email;
    private Timestamp createdAt;
    private Timestamp lastLogin;
    private boolean isActive;

    // Default constructor
    public User() {
        this.role = Role.RECEPTIONIST;
        this.isActive = true;
    }

    // Constructor for creating new user (without ID)
    public User(String username, String passwordHash, Role role, String fullName, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.isActive = true;
    }

    // Constructor for login (username and password only)
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = Role.RECEPTIONIST;
        this.isActive = true;
    }

    // Getters and Setters

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setRoleFromString(String roleStr) {
        if (roleStr != null) {
            this.role = Role.valueOf(roleStr.toUpperCase());
        }
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(Timestamp lastLogin) {
        this.lastLogin = lastLogin;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    // Utility methods

    /**
     * Check if user has admin role
     */
    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    /**
     * Check if user has manager role
     */
    public boolean isManager() {
        return this.role == Role.MANAGER;
    }

    /**
     * Check if user has receptionist role
     */
    public boolean isReceptionist() {
        return this.role == Role.RECEPTIONIST;
    }

    /**
     * Check if user can access admin functions
     */
    public boolean canAccessAdmin() {
        return this.role == Role.ADMIN;
    }

    /**
     * Check if user can access reports
     */
    public boolean canAccessReports() {
        return this.role == Role.ADMIN || this.role == Role.MANAGER;
    }

    /**
     * Check if user can manage reservations
     */
    public boolean canManageReservations() {
        return this.role == Role.ADMIN || this.role == Role.MANAGER || this.role == Role.RECEPTIONIST;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;

        return userId == user.userId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(userId);
    }
}
