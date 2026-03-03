package com.oceanview.resort.controller.servlet;

import com.oceanview.resort.model.User;
import com.oceanview.resort.service.impl.AuthServiceImpl;
import com.oceanview.resort.service.interfaces.AuthServiceInterface;
import com.oceanview.resort.util.SessionUtil;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication Servlet
 * Handles user login and logout
 *
 * SERVLET: Handles HTTP requests for authentication
 * Implements Controller pattern in MVC architecture
 */
@WebServlet("/login")
public class AuthServlet extends HttpServlet {

    private AuthServiceInterface authService;

    @Override
    public void init() throws ServletException {
        authService = new AuthServiceImpl();
    }

    /**
     * Handle GET requests
     * - Show login page
     * - Handle logout requests
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        // Handle logout
        if ("logout".equals(action)) {
            handleLogout(request, response);
            return;
        }

        // Show login page
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Handle POST requests
     * - Process login form submission
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("logout".equals(action)) {
            handleLogout(request, response);
            return;
        }

        handleLogin(request, response);
    }

    /**
     * Process user login
     */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get form parameters
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Validate input
        if (username == null || username.trim().isEmpty() ||
            password == null || password.isEmpty()) {

            request.setAttribute("error", "Username and password are required");
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp");
            dispatcher.forward(request, response);
            return;
        }

        // Authenticate user
        User user = authService.login(username, password);

        if (user == null) {
            // Login failed
            request.setAttribute("error", "Invalid username or password");
            request.setAttribute("username", username);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp");
            dispatcher.forward(request, response);
            return;
        }

        // Check if user is active
        if (!user.isActive()) {
            request.setAttribute("error", "Your account has been deactivated. Please contact administrator.");
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp");
            dispatcher.forward(request, response);
            return;
        }

        // Create user session
        SessionUtil.createUserSession(request, user);

        // Redirect to dashboard
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    /**
     * Process user logout
     */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Invalidate session
        SessionUtil.logout(request);

        // Redirect to login page with logout message
        response.sendRedirect(request.getContextPath() + "/login?logout=true");
    }
}
