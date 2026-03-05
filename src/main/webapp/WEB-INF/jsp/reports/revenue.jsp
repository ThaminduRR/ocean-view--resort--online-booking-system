<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="com.oceanview.resort.model.Reservation" %>
<%@ page import="com.oceanview.resort.util.DateUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Revenue Report - Ocean View Resort</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
        List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
        double totalRevenue = 0.0;
        int paidCount = 0;
        if (reservations != null) {
            for (Reservation r : reservations) {
                if (r.getTotalAmount() != null) {
                    totalRevenue += r.getTotalAmount();
                }
                if (r.getPaymentStatus() != null && "PAID".equalsIgnoreCase(r.getPaymentStatus().toString())) {
                    paidCount++;
                }
            }
        }
    %>

    <div class="header">
        <h1><a href="<%= request.getContextPath() %>/dashboard" class="brand-link">Ocean View Resort</a></h1>
        <div>
            <span><%= user.getFullName() != null ? user.getFullName() : user.getUsername() %></span>
            <a href="<%= request.getContextPath() %>/dashboard">Dashboard</a>
            <a href="<%= request.getContextPath() %>/reports">Reports</a>
            <a href="<%= request.getContextPath() %>/login?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h1>Revenue Report</h1>
            <a href="<%= request.getContextPath() %>/reports" class="btn btn-secondary">Back to Reports</a>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
        <% } %>

        <div class="card mb-3">
            <div class="card-body">
                <form action="<%= request.getContextPath() %>/reports" method="post" class="search-form">
                    <input type="hidden" name="action" value="filter">
                    <input type="hidden" name="reportType" value="revenue">
                    <div>
                        <label for="startDate" class="form-label mb-1">Start Date</label>
                        <input type="date" id="startDate" name="startDate" class="form-control"
                               value="<%= request.getAttribute("startDate") != null ? request.getAttribute("startDate") : "" %>" required>
                    </div>
                    <div>
                        <label for="endDate" class="form-label mb-1">End Date</label>
                        <input type="date" id="endDate" name="endDate" class="form-control"
                               value="<%= request.getAttribute("endDate") != null ? request.getAttribute("endDate") : "" %>" required>
                    </div>
                    <button type="submit" class="btn btn-primary">Apply Range</button>
                </form>
            </div>
        </div>

        <div class="stats-grid">
            <div class="stat-card green">
                <div class="label">Reservations</div>
                <div class="value"><%= reservations != null ? reservations.size() : 0 %></div>
            </div>
            <div class="stat-card blue">
                <div class="label">Paid Reservations</div>
                <div class="value"><%= paidCount %></div>
            </div>
            <div class="stat-card orange">
                <div class="label">Total Revenue</div>
                <div class="value">LKR <%= String.format("%,.2f", totalRevenue) %></div>
            </div>
        </div>

        <div class="card">
            <div class="card-body">
                <% if (reservations == null || reservations.isEmpty()) { %>
                    <div class="empty-state">No revenue records for selected period.</div>
                <% } else { %>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead>
                                <tr>
                                    <th>Reservation ID</th>
                                    <th>Guest</th>
                                    <th>Check-in</th>
                                    <th>Check-out</th>
                                    <th>Payment Status</th>
                                    <th>Amount</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% for (Reservation r : reservations) { %>
                                <tr>
                                    <td><%= r.getReservationId() %></td>
                                    <td><%= r.getGuestName() %></td>
                                    <td><%= DateUtil.formatDisplayDate(r.getCheckIn()) %></td>
                                    <td><%= DateUtil.formatDisplayDate(r.getCheckOut()) %></td>
                                    <td><%= r.getPaymentStatus() != null ? r.getPaymentStatus() : "N/A" %></td>
                                    <td>LKR <%= String.format("%,.2f", r.getTotalAmount() != null ? r.getTotalAmount() : 0.0) %></td>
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
