<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.ValidationUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body class="screen-center">
    <div class="login-container">
        <div class="logo mb-4">
            <h1 class="h3 mb-2">Ocean View Resort</h1>
            <p class="mb-0">Room Reservation System</p>
        </div>

        <%-- Display logout success message --%>
        <% if ("true".equals(request.getParameter("logout"))) { %>
            <div class="alert alert-success">
                You have been logged out successfully.
            </div>
        <% } %>

        <%-- Display error message --%>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">
                <%= request.getAttribute("error") %>
            </div>
        <% } %>

        <form action="<%= request.getContextPath() %>/login" method="post" class="text-start">
            <div class="form-group">
                <label for="username" class="form-label">Username</label>
                <input type="text" id="username" name="username"
                       value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>"
                       placeholder="Enter your username" class="form-control" required autofocus>
            </div>

            <div class="form-group">
                <label for="password" class="form-label">Password</label>
                <input type="password" id="password" name="password"
                       placeholder="Enter your password" class="form-control" required>
            </div>

            <button type="submit" class="btn btn-primary btn-login">Sign In</button>
        </form>

        <div class="info mt-4 text-start">
            <p><strong>Demo Credentials:</strong></p>
            <p>Admin: <code>admin</code> / <code>admin123</code></p>
            <p>Reception: <code>reception</code> / <code>reception123</code></p>
            <p>Manager: <code>manager</code> / <code>manager123</code></p>
        </div>

        <div class="copyright mt-3">
            &copy; 2024 Ocean View Resort, Galle. All rights reserved.
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

