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
    <title>Reports - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
        Map<String, Object> stats = (Map<String, Object>) request.getAttribute("stats");
        List<Reservation> todayReservations = (List<Reservation>) request.getAttribute("todayReservations");
    %>

    <div class="header">
        <h1><a href="<%= request.getContextPath() %>/dashboard" class="brand-link">Ocean View Resort</a></h1>
        <div>
            <span><%= user.getFullName() != null ? user.getFullName() : user.getUsername() %></span>
            <a href="<%= request.getContextPath() %>/dashboard">Dashboard</a>
            <a href="<%= request.getContextPath() %>/reservations?action=list">Reservations</a>
            <a href="<%= request.getContextPath() %>/help">Help</a>
            <a href="<%= request.getContextPath() %>/login?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <a href="<%= request.getContextPath() %>/dashboard" class="back-link">← Back to Dashboard</a>
            <h1>Reports & Analytics</h1>
        </div>

        <div class="stats-grid">
            <div class="stat-card blue">
                <div class="label">Total Bookings</div>
                <div class="value"><%= stats != null ? stats.get("totalReservations") : 0 %></div>
            </div>
            <div class="stat-card green">
                <div class="label">Active Bookings</div>
                <div class="value"><%= stats != null ? stats.get("activeReservations") : 0 %></div>
            </div>
            <div class="stat-card orange">
                <div class="label">Checked In</div>
                <div class="value"><%= stats != null ? stats.get("checkedIn") : 0 %></div>
            </div>
            <div class="stat-card purple">
                <div class="label">Checked Out</div>
                <div class="value"><%= stats != null ? stats.get("checkedOut") : 0 %></div>
            </div>
        </div>

        <h2 class="h5 mb-3">Available Reports</h2>

        <div class="report-grid">
            <div class="report-card">
                <div class="icon"></div>
                <h3>Occupancy Report</h3>
                <p>View room occupancy statistics and availability</p>
                <a href="<%= request.getContextPath() %>/reports?type=occupancy" class="btn btn-primary">View Report</a>
            </div>

            <div class="report-card">
                <div class="icon"></div>
                <h3>Revenue Report</h3>
                <p>Analyze revenue and booking trends</p>
                <a href="<%= request.getContextPath() %>/reports?type=revenue" class="btn btn-primary">View Report</a>
            </div>

            <div class="report-card">
                <div class="icon"></div>
                <h3>All Reservations</h3>
                <p>Complete list of all reservations</p>
                <a href="<%= request.getContextPath() %>/reports?type=all" class="btn btn-primary">View Report</a>
            </div>

            <div class="report-card">
                <div class="icon"></div>
                <h3>Today's Activity</h3>
                <p>Check-ins and check-outs for today</p>
                <a href="<%= request.getContextPath() %>/dashboard" class="btn btn-primary">View Dashboard</a>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h3>Today's Reservations</h3>
            </div>
            <div class="card-body">
                <% if (todayReservations == null || todayReservations.isEmpty()) { %>
                    <div class="empty-state">
                        No reservations for today.
                    </div>
                <% } else { %>
                    <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Reservation ID</th>
                                <th>Guest Name</th>
                                <th>Room Type</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Reservation r : todayReservations) { %>
                            <tr>
                                <td><%= r.getReservationId() %></td>
                                <td><%= r.getGuestName() %></td>
                                <td><%= r.getRoomTypeName() != null ? r.getRoomTypeName() : "N/A" %></td>
                                <td><span class="badge badge-<%= r.getStatus().toString().toLowerCase().replace('_', '-') %>"><%= r.getStatus() %></span></td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                    </div>
                <% } %>
            </div>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

