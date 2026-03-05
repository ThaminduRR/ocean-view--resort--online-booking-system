<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%@ page import="com.oceanview.resort.model.Reservation" %>
<%@ page import="com.oceanview.resort.util.DateUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <%
        // Check if user is logged in
        if (!SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = SessionUtil.getCurrentUser(request);
        Map<String, Object> stats = (Map<String, Object>) request.getAttribute("stats");
        Map<String, Object> todayActivity = (Map<String, Object>) request.getAttribute("todayActivity");
        List<Reservation> recentReservations = (List<Reservation>) request.getAttribute("recentReservations");
    %>

    <div class="header">
        <h1><a href="<%= request.getContextPath() %>/dashboard" class="brand-link">Ocean View Resort</a></h1>
        <div class="user-info">
            <span><%= user.getFullName() != null ? user.getFullName() : user.getUsername() %></span>
            <span>|</span>
            <span><%= user.getRole() %></span>
            <a href="<%= request.getContextPath() %>/login?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="welcome-banner">
            <h2>Welcome back, <%= user.getFullName() != null ? user.getFullName() : user.getUsername() %>!</h2>
            <p>Here's what's happening at Ocean View Resort today.</p>
        </div>

        <ul class="nav-menu">
            <li><a href="<%= request.getContextPath() %>/dashboard" class="active">Dashboard</a></li>
            <li><a href="<%= request.getContextPath() %>/reservations?action=list">Reservations</a></li>
            <li><a href="<%= request.getContextPath() %>/reservations?action=add">New Reservation</a></li>
            <li><a href="<%= request.getContextPath() %>/reports">Reports</a></li>
            <li><a href="<%= request.getContextPath() %>/help">Help</a></li>
        </ul>

        <div class="stats-grid">
            <div class="stat-card blue">
                <div class="label">Total Reservations</div>
                <div class="value"><%= stats != null ? stats.get("totalReservations") : 0 %></div>
            </div>
            <div class="stat-card green">
                <div class="label">Active Reservations</div>
                <div class="value"><%= stats != null ? stats.get("activeReservations") : 0 %></div>
            </div>
            <div class="stat-card orange">
                <div class="label">Today's Check-ins</div>
                <div class="value"><%= todayActivity != null ? todayActivity.get("checkIns") : 0 %></div>
            </div>
            <div class="stat-card red">
                <div class="label">Today's Check-outs</div>
                <div class="value"><%= todayActivity != null ? todayActivity.get("checkOuts") : 0 %></div>
            </div>
        </div>

        <div class="content-grid">
            <div class="card">
                <div class="card-header">
                    <h3>Recent Reservations</h3>
                </div>
                <div class="card-body">
                    <% if (recentReservations == null || recentReservations.isEmpty()) { %>
                        <div class="empty-state">
                            No reservations found. <a href="<%= request.getContextPath() %>/reservations?action=add" class="btn btn-primary btn-sm">Create your first reservation</a>
                        </div>
                    <% } else { %>
                        <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Reservation ID</th>
                                    <th>Guest Name</th>
                                    <th>Check-in</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% for (Reservation r : recentReservations) { %>
                                    <tr>
                                        <td><a href="<%= request.getContextPath() %>/reservations?action=view&id=<%= r.getReservationId() %>"><%= r.getReservationId() %></a></td>
                                        <td><%= r.getGuestName() %></td>
                                        <td><%= DateUtil.formatDisplayDate(r.getCheckIn()) %></td>
                                        <td><span class="badge badge-<%= r.getStatus().toString().toLowerCase().replace('_', '-') %>"><%= r.getStatus() %></span></td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>
                        </div>
                    <% } %>
                </div>
            </div>

            <div class="card">
                <div class="card-header">
                    <h3>Quick Actions</h3>
                </div>
                <div class="card-body">
                    <div class="p-3">
                        <p class="text-muted mb-3">What would you like to do?</p>
                        <div class="d-grid gap-2">
                            <a href="<%= request.getContextPath() %>/reservations?action=add" class="btn btn-primary">Create New Reservation</a>
                            <a href="<%= request.getContextPath() %>/reservations?action=list" class="btn btn-primary">View All Reservations</a>
                            <a href="<%= request.getContextPath() %>/reports" class="btn btn-primary">View Reports</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

