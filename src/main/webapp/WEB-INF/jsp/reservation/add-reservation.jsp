<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.oceanview.resort.util.SessionUtil" %>
<%@ page import="com.oceanview.resort.model.User" %>
<%@ page import="com.oceanview.resort.model.RoomType" %>
<%@ page import="java.util.List" %>
<%@ page import="com.oceanview.resort.model.Reservation" %>
<%@ page import="com.oceanview.resort.util.DateUtil" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <%
        Reservation titleReservation = (Reservation) request.getAttribute("reservation");
        boolean pageEdit = titleReservation != null && titleReservation.getReservationId() != null;
    %>
    <title><%= pageEdit ? "Edit Reservation" : "New Reservation" %> - Ocean View Resort</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/theme.css">
    <script>
        function updateRoomInfo() {
            const select = document.getElementById('roomTypeId');
            const roomInfo = document.getElementById('roomInfo');
            const option = select.options[select.selectedIndex];

            if (option && option.value) {
                const rate = option.getAttribute('data-rate');
                const maxOcc = option.getAttribute('data-max-occ');
                const totalRooms = option.getAttribute('data-total-rooms');
                const desc = option.getAttribute('data-desc');

                roomInfo.innerHTML =
                    '<strong>Rate:</strong> LKR ' + parseFloat(rate).toLocaleString() + ' per night<br>' +
                    '<strong>Max Occupancy:</strong> ' + maxOcc + ' guests<br>' +
                    '<strong>Total Rooms:</strong> ' + totalRooms + '<br>' +
                    '<em>' + desc + '</em>';
            } else {
                roomInfo.innerHTML = 'Select a room type to view details';
            }
        }
    </script>
</head>
<body>
    <%
        User user = SessionUtil.getCurrentUser(request);
        Reservation existingReservation = (Reservation) request.getAttribute("reservation");
        List<RoomType> roomTypes = (List<RoomType>) request.getAttribute("roomTypes");
        boolean isEdit = existingReservation != null && existingReservation.getReservationId() != null;
    %>

    <div class="header">
        <h1><a href="<%= request.getContextPath() %>/dashboard" class="brand-link">Ocean View Resort</a></h1>
        <div class="user-info">
            <span><%= user.getFullName() != null ? user.getFullName() : user.getUsername() %></span>
            <a href="<%= request.getContextPath() %>/dashboard">Dashboard</a>
            <a href="<%= request.getContextPath() %>/login?action=logout">Logout</a>
        </div>
    </div>

    <div class="container">
        <div class="page-header">
            <h1><%= isEdit ? "Edit Reservation" : "New Reservation" %></h1>
            <a href="<%= request.getContextPath() %>/dashboard">&larr; Back to Dashboard</a>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">
                <%= request.getAttribute("error") %>
            </div>
        <% } %>

        <div class="card">
            <form action="<%= request.getContextPath() %>/reservations?action=<%= isEdit ? "update" : "add" %>" method="post" id="reservationForm" class="p-4">
                <% if (isEdit) { %>
                    <input type="hidden" name="reservationId" value="<%= existingReservation.getReservationId() %>">
                <% } %>

                <h3 class="mb-3">Guest Information</h3>

                <div class="form-row">
                    <div class="form-group">
                        <label for="guestName">Guest Name <span class="required">*</span></label>
                        <input type="text" id="guestName" name="guestName" class="form-control" required
                               value="<%= existingReservation != null && existingReservation.getGuestName() != null ? existingReservation.getGuestName() : "" %>"
                               placeholder="Enter guest name">
                    </div>

                    <div class="form-group">
                        <label for="contactNumber">Contact Number <span class="required">*</span></label>
                        <input type="tel" id="contactNumber" name="contactNumber" class="form-control" required
                               value="<%= existingReservation != null && existingReservation.getContactNumber() != null ? existingReservation.getContactNumber() : "" %>"
                               placeholder="e.g., 0771234567">
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="guestEmail">Email Address</label>
                        <input type="email" id="guestEmail" name="guestEmail" class="form-control"
                               value="<%= existingReservation != null && existingReservation.getGuestEmail() != null ? existingReservation.getGuestEmail() : "" %>"
                               placeholder="guest@example.com">
                        <div class="help-text">Optional, for booking confirmation</div>
                    </div>

                    <div class="form-group">
                        <label for="numGuests">Number of Guests <span class="required">*</span></label>
                        <input type="number" id="numGuests" name="numGuests" class="form-control" min="1" max="10"
                               value="<%= existingReservation != null && existingReservation.getNumGuests() != null ? existingReservation.getNumGuests() : 1 %>" required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="address">Address</label>
                    <textarea id="address" name="address" class="form-control" placeholder="Enter guest address"><%= existingReservation != null && existingReservation.getAddress() != null ? existingReservation.getAddress() : "" %></textarea>
                </div>

                <h3 class="mt-4 mb-3">Booking Details</h3>

                <div class="form-group">
                    <label for="roomTypeId">Room Type <span class="required">*</span></label>
                    <select id="roomTypeId" name="roomTypeId" class="form-select" required onchange="updateRoomInfo()">
                        <option value="">-- Select Room Type --</option>
                        <% if (roomTypes != null) {
                            for (RoomType rt : roomTypes) { %>
                                <option value="<%= rt.getRoomTypeId() %>"
                                        data-rate="<%= rt.getRatePerNight() %>"
                                        data-max-occ="<%= rt.getMaxOccupancy() %>"
                                        data-total-rooms="<%= rt.getTotalRooms() %>"
                                        data-desc="<%= rt.getDescription() != null ? rt.getDescription() : "" %>"
                                        <%= existingReservation != null && rt.getRoomTypeId().equals(existingReservation.getRoomTypeId()) ? "selected" : "" %>>
                                    <%= rt.getTypeName() %> - LKR <%= String.format("%,.2f", rt.getRatePerNight()) %>/night
                                </option>
                        <%  }
                        } %>
                    </select>
                    <div id="roomInfo" class="room-info">Select a room type to view details</div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="checkIn">Check-in Date <span class="required">*</span></label>
                        <input type="date" id="checkIn" name="checkIn" class="form-control" required
                               <%= isEdit ? "" : "min=\"" + DateUtil.formatDate(new java.util.Date()) + "\"" %>
                               value="<%= existingReservation != null && existingReservation.getCheckIn() != null ? DateUtil.formatDate(existingReservation.getCheckIn()) : "" %>">
                    </div>

                    <div class="form-group">
                        <label for="checkOut">Check-out Date <span class="required">*</span></label>
                        <input type="date" id="checkOut" name="checkOut" class="form-control" required
                               <%= isEdit ? "" : "min=\"" + DateUtil.formatDate(new java.util.Date()) + "\"" %>
                               value="<%= existingReservation != null && existingReservation.getCheckOut() != null ? DateUtil.formatDate(existingReservation.getCheckOut()) : "" %>">
                    </div>
                </div>

                <div class="form-group">
                    <label for="specialRequests">Special Requests</label>
                    <textarea id="specialRequests" name="specialRequests" class="form-control"
                              placeholder="Any special requests or notes"><%= existingReservation != null && existingReservation.getSpecialRequests() != null ? existingReservation.getSpecialRequests() : "" %></textarea>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary"><%= isEdit ? "Update Reservation" : "Create Reservation" %></button>
                    <a href="<%= request.getContextPath() %>/dashboard" class="btn btn-secondary">Cancel</a>
                </div>
            </form>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
