<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<%@ page import="com.oceanview.resort.model.Bill" %>
<%@ page import="com.oceanview.resort.model.Reservation" %>
<%@ page import="com.oceanview.resort.util.DateUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Bill - Ocean View Resort</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
    <style>
        @media print {
            .page-header,
            .actions {
                display: none !important;
            }
        }
    </style>
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
        Bill bill = (Bill) request.getAttribute("bill");
        Reservation reservation = (Reservation) request.getAttribute("reservation");
        boolean isPrint = "true".equals(request.getAttribute("print"));
    %>

    <div class="container">
        <% if (!isPrint) { %>
        <div class="page-header">
            <a href="<%= request.getContextPath() %>/reservations?action=view&id=<%= reservation != null ? reservation.getReservationId() : "" %>">← Back to Reservation</a>
        </div>
        <% } %>

        <% if (bill != null && reservation != null) { %>
        <div class="bill">
            <div class="bill-header">
                <h1>Ocean View Resort</h1>
                <p>Room Reservation System - Official Bill</p>
            </div>

            <div class="bill-body">
                <div class="bill-section">
                    <h3>Bill Information</h3>
                    <div class="detail-row">
                        <span class="detail-label">Bill ID</span>
                        <span class="detail-value"><%= bill.getBillId() != null ? bill.getBillId() : "BILL-" + reservation.getReservationId() %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Reservation ID</span>
                        <span class="detail-value"><%= reservation.getReservationId() %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Date Generated</span>
                        <span class="detail-value"><%= DateUtil.formatDisplayDate(bill.getGeneratedAt() != null ? new java.util.Date(bill.getGeneratedAt().getTime()) : new java.util.Date()) %></span>
                    </div>
                </div>

                <div class="bill-section">
                    <h3>Guest Information</h3>
                    <div class="detail-row">
                        <span class="detail-label">Guest Name</span>
                        <span class="detail-value"><%= bill.getGuestName() %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Contact Number</span>
                        <span class="detail-value"><%= reservation.getContactNumber() %></span>
                    </div>
                </div>

                <div class="bill-section">
                    <h3>Stay Details</h3>
                    <div class="detail-row">
                        <span class="detail-label">Room Type</span>
                        <span class="detail-value"><%= bill.getRoomTypeName() %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Check-in</span>
                        <span class="detail-value"><%= DateUtil.formatDisplayDate(bill.getCheckIn()) %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Check-out</span>
                        <span class="detail-value"><%= DateUtil.formatDisplayDate(bill.getCheckOut()) %></span>
                    </div>
                    <div class="detail-row">
                        <span class="detail-label">Number of Nights</span>
                        <span class="detail-value"><%= bill.getNumNights() %> night(s)</span>
                    </div>
                </div>

                <div class="bill-section">
                    <h3>Charges</h3>
                    <div class="table-responsive">
                    <table class="bill-items table table-sm align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Description</th>
                                <th>Amount (LKR)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>
                                    <%= bill.getRoomTypeName() %><br>
                                    <small><%= bill.getNumNights() %> night(s) @ <%= bill.getFormattedRoomRate() %>/night</small>
                                </td>
                                <td><%= bill.getFormattedSubtotal() %></td>
                            </tr>
                            <tr>
                                <td>Tax (10%)</td>
                                <td><%= bill.getFormattedTaxAmount() %></td>
                            </tr>
                            <% if (bill.getDiscount() != null && bill.getDiscount() > 0) { %>
                            <tr>
                                <td>Discount</td>
                                <td class="text-success">- <%= bill.getFormattedDiscount() %></td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                    </div>

                    <div class="bill-totals">
                        <div class="total-row">
                            <span>Subtotal</span>
                            <span><%= bill.getFormattedSubtotal() %></span>
                        </div>
                        <div class="total-row">
                            <span>Tax (10%)</span>
                            <span><%= bill.getFormattedTaxAmount() %></span>
                        </div>
                        <% if (bill.getDiscount() != null && bill.getDiscount() > 0) { %>
                        <div class="total-row text-success">
                            <span>Discount</span>
                            <span>- <%= bill.getFormattedDiscount() %></span>
                        </div>
                        <% } %>
                        <div class="total-row final">
                            <span>TOTAL</span>
                            <span><%= bill.getFormattedTotal() %></span>
                        </div>
                    </div>
                </div>

                <div class="bill-section">
                    <h3>Payment Status</h3>
                    <div class="detail-row">
                        <span class="detail-label">Status</span>
                        <span class="detail-value">
                            <% if ("PAID".equals(bill.getStatus())) { %>
                                <span class="text-success fw-semibold">PAID</span>
                            <% } else { %>
                                <span class="text-danger fw-semibold">PENDING</span>
                            <% } %>
                        </span>
                    </div>
                    <% if (reservation.getPaymentMethod() != null) { %>
                    <div class="detail-row">
                        <span class="detail-label">Payment Method</span>
                        <span class="detail-value"><%= reservation.getPaymentMethod() %></span>
                    </div>
                    <% } %>
                </div>

                <div class="bill-info">
                    <strong>Terms & Conditions:</strong><br>
                    • Check-in time: 2:00 PM | Check-out time: 11:00 AM<br>
                    • Valid government ID required at check-in<br>
                    • Cancellation policy applies for advance bookings<br>
                    • For queries, contact: +94 91 2234567 | info@oceanview.com
                </div>
            </div>

            <% if (!isPrint) { %>
            <div class="actions">
                <button onclick="window.print()" class="btn btn-primary"> Print Bill</button>
                <a href="<%= request.getContextPath() %>/reservations?action=view&id=<%= reservation.getReservationId() %>" class="btn btn-secondary">Back to Reservation</a>
            </div>
            <% } %>
        </div>
        <% } else { %>
        <div class="bill">
            <div class="bill-body">
                <p class="text-center text-muted">Unable to generate bill. Reservation not found.</p>
            </div>
        </div>
        <% } %>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

