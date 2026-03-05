<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<%@ page import="com.oceanview.resort.model.Reservation" %>
<%@ page import="java.util.List" %>
<%@ page import="com.oceanview.resort.util.DateUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reservations - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
        List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
    %>

    <div class="header">
        <h1><a href="<%= request.getContextPath() %>/dashboard" class="brand-link">Ocean View Resort</a></h1>
        <div>
            <span><%= user.getFullName() != null ? user.getFullName() : user.getUsername() %></span>
            <a href="<%= request.getContextPath() %>/dashboard">Dashboard</a>
            <a href="<%= request.getContextPath() %>/login?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h1>Reservations</h1>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">
                <%= request.getAttribute("error") %>
            </div>
        <% } %>

        <% if (request.getAttribute("success") != null) { %>
            <div class="alert alert-success">
                <%= request.getAttribute("success") %>
            </div>
        <% } %>

        <div class="filters-panel">
            <div class="filters-head">
                <div>
                    <h2 class="h5 mb-1">Find And Filter Reservations</h2>
                    <p class="mb-0 text-muted">Search by guest details or quickly narrow results by status.</p>
                </div>
                <a href="<%= request.getContextPath() %>/reservations?action=add" class="btn btn-primary">New Reservation</a>
            </div>

            <form class="filter-form" action="<%= request.getContextPath() %>/reservations" method="post">
                <input type="hidden" name="action" value="search">
                <div class="filter-grid">
                    <div class="filter-field">
                        <label for="searchType" class="form-label mb-1">Search by</label>
                        <select id="searchType" name="searchType" class="form-select">
                            <option value="id" <%= "id".equals(request.getAttribute("searchType")) ? "selected" : "" %>>Reservation ID</option>
                            <option value="name" <%= "name".equals(request.getAttribute("searchType")) ? "selected" : "" %>>Guest Name</option>
                            <option value="contact" <%= "contact".equals(request.getAttribute("searchType")) ? "selected" : "" %>>Contact Number</option>
                        </select>
                    </div>
                    <div class="filter-field">
                        <label for="searchValue" class="form-label mb-1">Keyword</label>
                        <input type="text" id="searchValue" name="searchValue"
                               value="<%= request.getAttribute("searchValue") != null ? request.getAttribute("searchValue") : "" %>"
                               placeholder="Type value and search" class="form-control" required>
                    </div>
                    <div class="filter-actions">
                        <button type="submit" class="btn btn-primary">Search</button>
                        <a href="<%= request.getContextPath() %>/reservations?action=list" class="btn btn-outline-secondary">Clear</a>
                    </div>
                </div>
            </form>

            <form class="filter-form" action="<%= request.getContextPath() %>/reservations" method="get">
                <input type="hidden" name="action" value="list">
                <div class="filter-grid status-filter-grid">
                    <div class="filter-field">
                        <label for="status" class="form-label mb-1">Reservation status</label>
                        <select id="status" name="status" class="form-select">
                            <option value="">All Status</option>
                            <option value="confirmed" <%= "confirmed".equals(request.getAttribute("filterStatus")) ? "selected" : "" %>>Confirmed</option>
                            <option value="checked_in" <%= "checked_in".equals(request.getAttribute("filterStatus")) ? "selected" : "" %>>Checked In</option>
                            <option value="checked_out" <%= "checked_out".equals(request.getAttribute("filterStatus")) ? "selected" : "" %>>Checked Out</option>
                            <option value="cancelled" <%= "cancelled".equals(request.getAttribute("filterStatus")) ? "selected" : "" %>>Cancelled</option>
                        </select>
                    </div>
                    <div class="filter-actions">
                        <button type="submit" class="btn btn-primary">Apply Filter</button>
                        <a href="<%= request.getContextPath() %>/reservations?action=list" class="btn btn-outline-secondary">Reset</a>
                    </div>
                </div>
            </form>
        </div>

        <div class="card">
            <% if (reservations == null || reservations.isEmpty()) { %>
                <div class="empty-state p-4">
                    <h3>No reservations found</h3>
                    <p>Create a new reservation or adjust your search criteria.</p>
                </div>
            <% } else { %>
                <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead>
                        <tr>
                            <th>Reservation ID</th>
                            <th>Guest Name</th>
                            <th>Room Type</th>
                            <th>Check-in</th>
                            <th>Check-out</th>
                            <th>Amount</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Reservation r : reservations) { %>
                        <tr>
                            <td><strong><%= r.getReservationId() %></strong></td>
                            <td>
                                <%= r.getGuestName() %><br>
                                <small class="text-muted"><%= r.getContactNumber() %></small>
                            </td>
                            <td><%= r.getRoomTypeName() != null ? r.getRoomTypeName() : "N/A" %></td>
                            <td><%= DateUtil.formatDisplayDate(r.getCheckIn()) %></td>
                            <td><%= DateUtil.formatDisplayDate(r.getCheckOut()) %></td>
                            <td>LKR <%= String.format("%,.2f", r.getTotalAmount() != null ? r.getTotalAmount() : 0) %></td>
                            <td><span class="badge badge-<%= r.getStatus().toString().toLowerCase().replace('_', '-') %>"><%= r.getStatus() %></span></td>
                            <td>
                                <div class="reservation-actions">
                                <a href="<%= request.getContextPath() %>/reservations?action=view&id=<%= r.getReservationId() %>" class="btn btn-sm btn-action btn-action-view">View</a>
                                <% if (r.isActive()) { %>
                                    <a href="<%= request.getContextPath() %>/reservations?action=edit&id=<%= r.getReservationId() %>" class="btn btn-sm btn-action btn-action-edit">Edit</a>
                                    <a href="<%= request.getContextPath() %>/bill?reservationId=<%= r.getReservationId() %>" class="btn btn-sm btn-action btn-action-bill">Bill</a>
                                <% } %>
                                </div>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                </div>
            <% } %>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

