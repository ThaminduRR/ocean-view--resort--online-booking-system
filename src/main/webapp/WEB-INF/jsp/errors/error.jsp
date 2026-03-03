<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error - Ocean View Resort</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <div class="container py-5 error-container">
        <div class="card p-4">
            <h1 class="h3 mb-2">Something went wrong</h1>
            <p class="text-muted mb-4">
                The requested page could not be loaded.
            </p>
            <div class="alert alert-danger">
                Status: <%= request.getAttribute("javax.servlet.error.status_code") != null ? request.getAttribute("javax.servlet.error.status_code") : "Unknown" %>
            </div>
            <a href="<%= request.getContextPath() %>/dashboard" class="btn btn-primary me-2">Back to Dashboard</a>
            <a href="<%= request.getContextPath() %>/login" class="btn btn-secondary">Login</a>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
