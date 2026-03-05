<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<%@ page import="com.oceanview.resort.model.Reservation" %>
<%@ page import="com.oceanview.resort.util.DateUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>View Reservation - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
        Reservation reservation = (Reservation) request.getAttribute("reservation");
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
            <a href="<%= request.getContextPath() %>/reservations?action=list">← Back to Reservations</a>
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

        <% if (reservation != null) { %>
            <div class="card">
                <div class="card-header">
                    <h2><%= reservation.getGuestName() %></h2>
                    <div class="reservation-id"><%= reservation.getReservationId() %></div>
                </div>
                <div class="card-body">
                    <div class="detail-section">
                        <h3>Reservation Details</h3>
                        <div class="detail-grid">
                            <div class="detail-item">
                                <span class="detail-label">Room Type</span>
                                <span class="detail-value"><%= reservation.getRoomTypeName() != null ? reservation.getRoomTypeName() : "N/A" %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Status</span>
                                <span class="badge badge-<%= reservation.getStatus().toString().toLowerCase().replace('_', '-') %>"><%= reservation.getStatus() %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Check-in Date</span>
                                <span class="detail-value"><%= DateUtil.formatDisplayDate(reservation.getCheckIn()) %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Check-out Date</span>
                                <span class="detail-value"><%= DateUtil.formatDisplayDate(reservation.getCheckOut()) %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Number of Nights</span>
                                <span class="detail-value"><%= reservation.getNumNights() %> night(s)</span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Guests</span>
                                <span class="detail-value"><%= reservation.getNumGuests() %> person(s)</span>
                            </div>
                        </div>
                    </div>

                    <div class="detail-section">
                        <h3>Guest Information</h3>
                        <div class="detail-grid">
                            <div class="detail-item">
                                <span class="detail-label">Full Name</span>
                                <span class="detail-value"><%= reservation.getGuestName() %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Contact Number</span>
                                <span class="detail-value"><%= reservation.getContactNumber() %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Email</span>
                                <span class="detail-value"><%= reservation.getGuestEmail() != null ? reservation.getGuestEmail() : "Not provided" %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Address</span>
                                <span class="detail-value"><%= reservation.getAddress() != null ? reservation.getAddress() : "Not provided" %></span>
                            </div>
                        </div>
                    </div>

                    <div class="detail-section">
                        <h3>Payment Details</h3>
                        <div class="detail-grid">
                            <div class="detail-item">
                                <span class="detail-label">Room Rate</span>
                                <span class="detail-value">LKR <%= String.format("%,.2f", reservation.getRoomRate() != null ? reservation.getRoomRate() : 0) %> per night</span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Payment Status</span>
                                <span class="detail-value"><%= reservation.getPaymentStatus() %></span>
                            </div>
                            <div class="detail-item detail-item-wide">
                                <span class="detail-label">Total Amount</span>
                                <span class="amount-display">LKR <%= String.format("%,.2f", reservation.getTotalAmount() != null ? reservation.getTotalAmount() : 0) %></span>
                            </div>
                        </div>
                    </div>

                    <% if (reservation.getSpecialRequests() != null && !reservation.getSpecialRequests().trim().isEmpty()) { %>
                    <div class="detail-section">
                        <h3>Special Requests</h3>
                        <p class="text-muted"><%= reservation.getSpecialRequests() %></p>
                    </div>
                    <% } %>

                    <div class="detail-section">
                        <h3>Additional Information</h3>
                        <div class="detail-grid">
                            <div class="detail-item">
                                <span class="detail-label">Reservation ID</span>
                                <span class="detail-value"><%= reservation.getReservationId() %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Created On</span>
                                <span class="detail-value"><%= DateUtil.formatDateTime(reservation.getCreatedAt()) %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Created By</span>
                                <span class="detail-value"><%= reservation.getCreatedByUsername() != null ? reservation.getCreatedByUsername() : "System" %></span>
                            </div>
                            <div class="detail-item">
                                <span class="detail-label">Last Updated</span>
                                <span class="detail-value"><%= reservation.getUpdatedAt() != null ? DateUtil.formatDateTime(reservation.getUpdatedAt()) : "Never" %></span>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="actions">
                    <% if (reservation.isActive()) { %>
                        <a href="<%= request.getContextPath() %>/reservations?action=edit&id=<%= reservation.getReservationId() %>" class="btn btn-primary">Edit Reservation</a>
                        <a href="<%= request.getContextPath() %>/bill?reservationId=<%= reservation.getReservationId() %>" class="btn btn-success">View Bill</a>
                        <form action="<%= request.getContextPath() %>/reservations" method="post" class="d-inline">
                            <input type="hidden" name="action" value="cancel">
                            <input type="hidden" name="id" value="<%= reservation.getReservationId() %>">
                            <button type="submit" class="btn btn-danger"
                                    onclick="return confirm('Are you sure you want to cancel this reservation?');">Cancel Reservation</button>
                        </form>
                    <% } %>
                    <a href="<%= request.getContextPath() %>/reservations?action=list" class="btn btn-secondary">Back to List</a>
                </div>
            </div>
        <% } else { %>
            <div class="card">
                <div class="card-body">
                    <p class="text-center text-muted">Reservation not found.</p>
                </div>
            </div>
        <% } %>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

