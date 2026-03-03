package com.oceanview.resort.controller.servlet;

import com.oceanview.resort.model.Reservation;
import com.oceanview.resort.model.RoomType;
import com.oceanview.resort.service.impl.ReservationServiceImpl;
import com.oceanview.resort.service.interfaces.ReservationServiceInterface;
import com.oceanview.resort.util.SessionUtil;
import com.oceanview.resort.util.DateUtil;
import com.oceanview.resort.util.ValidationUtil;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Reservation Servlet
 * Handles all reservation operations: Create, Read, Update, Delete
 *
 * SERVLET: Implements Controller pattern for reservation management
 * Handles both GET (display forms/data) and POST (process form submissions)
 */
@WebServlet("/reservations")
public class ReservationServlet extends HttpServlet {

    private ReservationServiceInterface reservationService;

    @Override
    public void init() throws ServletException {
        reservationService = new ReservationServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "add":
                showAddForm(request, response);
                break;

            case "edit":
                showEditForm(request, response);
                break;

            case "view":
                viewReservation(request, response);
                break;

            case "list":
            default:
                listReservations(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "add";
        }

        switch (action) {
            case "add":
                createReservation(request, response);
                break;

            case "update":
                updateReservation(request, response);
                break;

            case "cancel":
                cancelReservation(request, response);
                break;

            case "delete":
                deleteReservation(request, response);
                break;

            case "search":
                searchReservations(request, response);
                break;

            case "check-availability":
                checkAvailability(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/reservations?action=list");
                break;
        }
    }

    /**
     * Show form to add new reservation
     */
    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get all room types for dropdown
        List<RoomType> roomTypes = reservationService.getAllRoomTypes();
        request.setAttribute("roomTypes", roomTypes);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reservation/add-reservation.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Show form to edit existing reservation
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("id");
        if (reservationId == null || reservationId.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/reservations?action=list");
            return;
        }

        Reservation reservation = reservationService.getReservation(reservationId);
        if (reservation == null) {
            request.setAttribute("error", "Reservation not found");
            listReservations(request, response);
            return;
        }

        // Can't edit checked-out or cancelled reservations
        if (reservation.getStatus() == Reservation.Status.CHECKED_OUT ||
            reservation.getStatus() == Reservation.Status.CANCELLED) {
            request.setAttribute("error", "Cannot edit " + reservation.getStatus() + " reservations");
            viewReservation(request, response);
            return;
        }

        List<RoomType> roomTypes = reservationService.getAllRoomTypes();
        request.setAttribute("reservation", reservation);
        request.setAttribute("roomTypes", roomTypes);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reservation/add-reservation.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * View single reservation details
     */
    private void viewReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("id");
        if (reservationId == null || reservationId.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/reservations?action=list");
            return;
        }

        Reservation reservation = reservationService.getReservation(reservationId);
        if (reservation == null) {
            request.setAttribute("error", "Reservation not found");
            listReservations(request, response);
            return;
        }

        request.setAttribute("reservation", reservation);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reservation/view-reservation.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * List all reservations with optional filtering
     */
    private void listReservations(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String status = request.getParameter("status");
        List<Reservation> reservations;

        if (status != null && !status.isEmpty()) {
            try {
                Reservation.Status resStatus = Reservation.Status.valueOf(status.toUpperCase());
                reservations = reservationService.getReservationsByStatus(resStatus);
                request.setAttribute("filterStatus", status);
            } catch (IllegalArgumentException e) {
                reservations = reservationService.getAllReservations();
            }
        } else {
            reservations = reservationService.getAllReservations();
        }

        request.setAttribute("reservations", reservations);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reservation/list-reservations.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Process create reservation form submission
     */
    private void createReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get form parameters
        String guestName = request.getParameter("guestName");
        String guestEmail = request.getParameter("guestEmail");
        String address = request.getParameter("address");
        String contactNumber = request.getParameter("contactNumber");
        String roomTypeIdStr = request.getParameter("roomTypeId");
        String checkInStr = request.getParameter("checkIn");
        String checkOutStr = request.getParameter("checkOut");
        String numGuestsStr = request.getParameter("numGuests");
        String specialRequests = request.getParameter("specialRequests");

        // Create reservation object
        Reservation reservation = new Reservation();
        reservation.setGuestName(guestName);
        reservation.setGuestEmail(guestEmail);
        reservation.setAddress(address);
        reservation.setContactNumber(contactNumber);

        try {
            reservation.setRoomTypeId(Integer.parseInt(roomTypeIdStr));
            reservation.setCheckIn(new Date(DateUtil.parseDate(checkInStr).getTime()));
            reservation.setCheckOut(new Date(DateUtil.parseDate(checkOutStr).getTime()));
            reservation.setNumGuests(Integer.parseInt(numGuestsStr));
        } catch (Exception e) {
            request.setAttribute("error", "Invalid input data");
            showAddForm(request, response);
            return;
        }

        reservation.setSpecialRequests(specialRequests);
        reservation.setCreatedBy(SessionUtil.getCurrentUserId(request));

        // Validate and create
        Map<String, Object> validation = reservationService.validateReservation(reservation);

        if (!(Boolean) validation.get("valid")) {
            request.setAttribute("error", validation.get("message"));
            request.setAttribute("reservation", reservation);
            showAddForm(request, response);
            return;
        }

        Reservation created = reservationService.createReservation(reservation);

        if (created != null) {
            request.setAttribute("success", "Reservation created successfully!");
            request.setAttribute("reservation", created);
            viewReservation(request, response);
        } else {
            request.setAttribute("error", "Failed to create reservation");
            showAddForm(request, response);
        }
    }

    /**
     * Process update reservation form submission
     */
    private void updateReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("reservationId");

        if (reservationId == null || reservationId.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/reservations?action=list");
            return;
        }

        // Get existing reservation
        Reservation existing = reservationService.getReservation(reservationId);
        if (existing == null) {
            request.setAttribute("error", "Reservation not found");
            listReservations(request, response);
            return;
        }

        // Update fields
        existing.setGuestName(request.getParameter("guestName"));
        existing.setGuestEmail(request.getParameter("guestEmail"));
        existing.setAddress(request.getParameter("address"));
        existing.setContactNumber(request.getParameter("contactNumber"));

        try {
            existing.setRoomTypeId(Integer.parseInt(request.getParameter("roomTypeId")));
            existing.setCheckIn(new Date(DateUtil.parseDate(request.getParameter("checkIn")).getTime()));
            existing.setCheckOut(new Date(DateUtil.parseDate(request.getParameter("checkOut")).getTime()));
            existing.setNumGuests(Integer.parseInt(request.getParameter("numGuests")));
        } catch (Exception e) {
            request.setAttribute("error", "Invalid input data");
            request.setAttribute("reservation", existing);
            showEditForm(request, response);
            return;
        }

        existing.setSpecialRequests(request.getParameter("specialRequests"));

        // Get status if provided
        String statusStr = request.getParameter("status");
        if (statusStr != null && !statusStr.isEmpty()) {
            existing.setStatusFromString(statusStr);
        }

        // Validate and update
        if (reservationService.updateReservation(existing)) {
            request.setAttribute("success", "Reservation updated successfully!");
            viewReservation(request, response);
        } else {
            request.setAttribute("error", "Failed to update reservation");
            showEditForm(request, response);
        }
    }

    /**
     * Cancel a reservation
     */
    private void cancelReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("id");

        if (reservationId != null && !reservationId.trim().isEmpty()) {
            if (reservationService.cancelReservation(reservationId)) {
                request.setAttribute("success", "Reservation cancelled successfully");
            } else {
                request.setAttribute("error", "Failed to cancel reservation");
            }
        }

        viewReservation(request, response);
    }

    /**
     * Delete a reservation permanently
     */
    private void deleteReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("id");

        if (reservationId != null && !reservationId.trim().isEmpty()) {
            if (reservationService.deleteReservation(reservationId)) {
                request.setAttribute("success", "Reservation deleted successfully");
            } else {
                request.setAttribute("error", "Failed to delete reservation");
            }
        }

        listReservations(request, response);
    }

    /**
     * Search reservations
     */
    private void searchReservations(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String searchType = request.getParameter("searchType");
        String searchValue = request.getParameter("searchValue");

        List<Reservation> reservations = null;

        if ("name".equals(searchType) && searchValue != null && !searchValue.trim().isEmpty()) {
            reservations = reservationService.searchByGuestName(searchValue);
        } else if ("contact".equals(searchType) && searchValue != null && !searchValue.trim().isEmpty()) {
            reservations = reservationService.searchByContactNumber(searchValue);
        } else if ("id".equals(searchType) && searchValue != null && !searchValue.trim().isEmpty()) {
            Reservation r = reservationService.getReservation(searchValue);
            if (r != null) {
                reservations = java.util.Collections.singletonList(r);
            }
        }

        if (reservations != null && !reservations.isEmpty()) {
            request.setAttribute("reservations", reservations);
            request.setAttribute("searchType", searchType);
            request.setAttribute("searchValue", searchValue);
        } else {
            request.setAttribute("error", "No reservations found matching your criteria");
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reservation/list-reservations.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Check room availability (AJAX endpoint)
     */
    private void checkAvailability(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String roomTypeIdStr = request.getParameter("roomTypeId");
        String checkInStr = request.getParameter("checkIn");
        String checkOutStr = request.getParameter("checkOut");

        try {
            int roomTypeId = Integer.parseInt(roomTypeIdStr);
            Date checkIn = new Date(DateUtil.parseDate(checkInStr).getTime());
            Date checkOut = new Date(DateUtil.parseDate(checkOutStr).getTime());

            int available = reservationService.checkAvailability(roomTypeId, checkIn, checkOut);

            response.setContentType("application/json");
            response.getWriter().write("{\"available\": " + available + "}");

        } catch (Exception e) {
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Invalid parameters\"}");
        }
    }
}
