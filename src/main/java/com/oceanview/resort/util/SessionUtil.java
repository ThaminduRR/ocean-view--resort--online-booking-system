package com.oceanview.resort.util;

import com.oceanview.resort.model.User;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Session Utility Class
 * Manages user sessions and authentication state
 *
 * SESSION MANAGEMENT: Implement proper session handling
 * with timeout and secure attributes
 */
public class SessionUtil {

    // Session attribute keys
    public static final String USER_SESSION = "user";
    public static final String USER_ID = "userId";
    public static final String USERNAME = "username";
    public static final String USER_ROLE = "userRole";
    public static final String LAST_ACTIVITY = "lastActivity";

    // Session timeout in seconds (30 minutes)
    public static final int SESSION_TIMEOUT = 30 * 60;

    /**
     * Create a new user session after successful login
     *
     * @param request The HTTP request
     * @param user The authenticated user
     */
    public static void createUserSession(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(true);
        session.setAttribute(USER_SESSION, user);
        session.setAttribute(USER_ID, user.getUserId());
        session.setAttribute(USERNAME, user.getUsername());
        session.setAttribute(USER_ROLE, user.getRole().toString());
        session.setAttribute(LAST_ACTIVITY, System.currentTimeMillis());
        session.setMaxInactiveInterval(SESSION_TIMEOUT);
    }

    /**
     * Check if user is logged in
     *
     * @param request The HTTP request
     * @return true if user is logged in, false otherwise
     */
    public static boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(USER_SESSION) != null;
    }

    /**
     * Get the current logged-in user
     *
     * @param request The HTTP request
     * @return The User object or null if not logged in
     */
    public static User getCurrentUser(HttpServletRequest request) {
        if (!isLoggedIn(request)) {
            return null;
        }
        HttpSession session = request.getSession(false);
        return (User) session.getAttribute(USER_SESSION);
    }

    /**
     * Get current user ID
     *
     * @param request The HTTP request
     * @return The user ID or -1 if not logged in
     */
    public static int getCurrentUserId(HttpServletRequest request) {
        if (!isLoggedIn(request)) {
            return -1;
        }
        HttpSession session = request.getSession(false);
        Object userId = session.getAttribute(USER_ID);
        if (userId instanceof Integer) {
            return (Integer) userId;
        }
        return -1;
    }

    /**
     * Get current username
     *
     * @param request The HTTP request
     * @return The username or null if not logged in
     */
    public static String getCurrentUsername(HttpServletRequest request) {
        if (!isLoggedIn(request)) {
            return null;
        }
        HttpSession session = request.getSession(false);
        return (String) session.getAttribute(USERNAME);
    }

    /**
     * Get current user role
     *
     * @param request The HTTP request
     * @return The user role or null if not logged in
     */
    public static String getCurrentUserRole(HttpServletRequest request) {
        if (!isLoggedIn(request)) {
            return null;
        }
        HttpSession session = request.getSession(false);
        return (String) session.getAttribute(USER_ROLE);
    }

    /**
     * Check if current user has admin role
     *
     * @param request The HTTP request
     * @return true if user is admin, false otherwise
     */
    public static boolean isAdmin(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return "ADMIN".equals(role);
    }

    /**
     * Check if current user has manager role
     *
     * @param request The HTTP request
     * @return true if user is manager or admin, false otherwise
     */
    public static boolean isManager(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return "MANAGER".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Check if current user has receptionist role
     *
     * @param request The HTTP request
     * @return true if user is receptionist, manager, or admin, false otherwise
     */
    public static boolean isReceptionist(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return "RECEPTIONIST".equals(role) || "MANAGER".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Check if current user has permission to access a resource
     *
     * @param request The HTTP request
     * @param requiredRole The required role
     * @return true if user has required role, false otherwise
     */
    public static boolean hasRole(HttpServletRequest request, String requiredRole) {
        if (requiredRole == null) {
            return true;
        }
        String currentRole = getCurrentUserRole(request);

        // Admin has access to everything
        if ("ADMIN".equals(currentRole)) {
            return true;
        }

        // Manager has access to receptionist and manager resources
        if ("MANAGER".equals(currentRole)) {
            return !"ADMIN".equals(requiredRole);
        }

        // Receptionist only has access to receptionist resources
        return currentRole.equals(requiredRole);
    }

    /**
     * Invalidate session (logout)
     *
     * @param request The HTTP request
     */
    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Update last activity timestamp
     *
     * @param request The HTTP request
     */
    public static void updateLastActivity(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(LAST_ACTIVITY, System.currentTimeMillis());
        }
    }

    /**
     * Get session creation time
     *
     * @param request The HTTP request
     * @return Session creation time in milliseconds since epoch
     */
    public static long getSessionCreationTime(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return session.getCreationTime();
        }
        return 0;
    }

    /**
     * Get last accessed time
     *
     * @param request The HTTP request
     * @return Last accessed time in milliseconds since epoch
     */
    public static long getLastAccessedTime(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return session.getLastAccessedTime();
        }
        return 0;
    }

    /**
     * Get session timeout in seconds
     *
     * @param request The HTTP request
     * @return Session timeout in seconds
     */
    public static int getSessionTimeout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return session.getMaxInactiveInterval();
        }
        return 0;
    }

    /**
     * Set session attribute
     *
     * @param request The HTTP request
     * @param name Attribute name
     * @param value Attribute value
     */
    public static void setAttribute(HttpServletRequest request, String name, Object value) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(name, value);
        }
    }

    /**
     * Get session attribute
     *
     * @param request The HTTP request
     * @param name Attribute name
     * @return Attribute value or null if not found
     */
    public static Object getAttribute(HttpServletRequest request, String name) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return session.getAttribute(name);
        }
        return null;
    }

    /**
     * Remove session attribute
     *
     * @param request The HTTP request
     * @param name Attribute name
     */
    public static void removeAttribute(HttpServletRequest request, String name) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(name);
        }
    }

    /**
     * Check if session is about to expire (within 5 minutes)
     *
     * @param request The HTTP request
     * @return true if session expires in less than 5 minutes
     */
    public static boolean isSessionExpiringSoon(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        long lastAccessed = session.getLastAccessedTime();
        long now = System.currentTimeMillis();
        long timeoutMillis = session.getMaxInactiveInterval() * 1000L;
        long elapsed = now - lastAccessed;

        return (timeoutMillis - elapsed) < (5 * 60 * 1000); // Less than 5 minutes remaining
    }
}
