package com.oceanview.resort.service.impl;

import com.oceanview.resort.factory.DAOFactory;
import com.oceanview.resort.model.*;
import com.oceanview.resort.service.interfaces.ReservationServiceInterface;
import com.oceanview.resort.util.DateUtil;
import com.oceanview.resort.util.ValidationUtil;

import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reservation Service Implementation
 * Implements business logic for reservation management
 */
public class ReservationServiceImpl implements ReservationServiceInterface {

    private final DAOFactory daoFactory;

    public ReservationServiceImpl() {
        this.daoFactory = DAOFactory.getInstance();
    }

    public ReservationServiceImpl(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    @Override
    public Reservation createReservation(Reservation reservation) {
        // Validate reservation
        Map<String, Object> validation = validateReservation(reservation, false);
        if (!(Boolean) validation.get("valid")) {
            return null;
        }

        // Get room type to set rate
        RoomType roomType = daoFactory.getRoomTypeDAO().findById(reservation.getRoomTypeId());
        if (roomType == null) {
            return null;
        }

        // Calculate nights and set rate
        int nights = DateUtil.calculateNights(reservation.getCheckIn(), reservation.getCheckOut());
        reservation.setNumNights(nights);
        reservation.setRoomRate(roomType.getRatePerNight());
        reservation.calculateTotal();

        // Generate unique reservation ID
        String reservationId = generateReservationId();
        reservation.setReservationId(reservationId);

        // Set default values
        if (reservation.getStatus() == null) {
            reservation.setStatus(Reservation.Status.CONFIRMED);
        }
        if (reservation.getPaymentStatus() == null) {
            reservation.setPaymentStatus(Reservation.PaymentStatus.PENDING);
        }

        // Save reservation
        if (daoFactory.getReservationDAO().save(reservation)) {
            return getReservation(reservationId);
        }

        return null;
    }

    @Override
    public boolean updateReservation(Reservation reservation) {
        if (reservation == null || reservation.getReservationId() == null) {
            return false;
        }

        // Validate the updated reservation
        Map<String, Object> validation = validateReservation(reservation, true);
        if (!(Boolean) validation.get("valid")) {
            return false;
        }

        // Recalculate if dates or room type changed
        RoomType roomType = daoFactory.getRoomTypeDAO().findById(reservation.getRoomTypeId());
        if (roomType != null) {
            int nights = DateUtil.calculateNights(reservation.getCheckIn(), reservation.getCheckOut());
            reservation.setNumNights(nights);
            reservation.setRoomRate(roomType.getRatePerNight());
            reservation.calculateTotal();
        }

        return daoFactory.getReservationDAO().update(reservation);
    }

    @Override
    public Reservation getReservation(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return null;
        }
        return daoFactory.getReservationDAO().findById(reservationId.trim());
    }

    @Override
    public List<Reservation> getAllReservations() {
        return daoFactory.getReservationDAO().findAll();
    }

    @Override
    public List<Reservation> searchByGuestName(String guestName) {
        if (guestName == null || guestName.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return daoFactory.getReservationDAO().findByGuestName(guestName.trim());
    }

    @Override
    public List<Reservation> searchByContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return daoFactory.getReservationDAO().findByContactNumber(contactNumber.trim());
    }

    @Override
    public List<Reservation> getReservationsByStatus(Reservation.Status status) {
        if (status == null) {
            return new java.util.ArrayList<>();
        }
        return daoFactory.getReservationDAO().findByStatus(status);
    }

    @Override
    public List<Reservation> getReservationsByDateRange(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return new java.util.ArrayList<>();
        }
        return daoFactory.getReservationDAO().findByDateRange(startDate, endDate);
    }

    @Override
    public int checkAvailability(Integer roomTypeId, Date checkIn, Date checkOut) {
        if (roomTypeId == null || checkIn == null || checkOut == null) {
            return 0;
        }

        // Check if room type exists
        RoomType roomType = daoFactory.getRoomTypeDAO().findById(roomTypeId);
        if (roomType == null) {
            return 0;
        }

        // Check for conflicts
        List<Reservation> conflicts = daoFactory.getReservationDAO()
                .findConflictingReservations(roomTypeId, checkIn, checkOut);

        int available = roomType.getTotalRooms() - conflicts.size();
        return Math.max(0, available);
    }

    @Override
    public Map<String, Object> validateReservation(Reservation reservation) {
        return validateReservation(reservation, false);
    }

    private Map<String, Object> validateReservation(Reservation reservation, boolean allowPastCheckIn) {
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("message", "Validation successful");

        if (reservation == null) {
            result.put("valid", false);
            result.put("message", "Reservation cannot be null");
            return result;
        }

        // Validate guest name
        if (!ValidationUtil.isValidName(reservation.getGuestName())) {
            result.put("valid", false);
            result.put("message", ValidationUtil.getErrorMessage("guest_name", null));
            return result;
        }

        // Validate contact number
        if (!ValidationUtil.isValidPhone(reservation.getContactNumber())) {
            result.put("valid", false);
            result.put("message", ValidationUtil.getErrorMessage("contact", null));
            return result;
        }

        // Validate guest email (optional)
        if (reservation.getGuestEmail() != null && !reservation.getGuestEmail().trim().isEmpty()) {
            if (!ValidationUtil.isValidEmail(reservation.getGuestEmail())) {
                result.put("valid", false);
                result.put("message", ValidationUtil.getErrorMessage("email", null));
                return result;
            }
        }

        // Validate room type
        if (reservation.getRoomTypeId() == null) {
            result.put("valid", false);
            result.put("message", "Room type must be selected");
            return result;
        }

        RoomType roomType = daoFactory.getRoomTypeDAO().findById(reservation.getRoomTypeId());
        if (roomType == null) {
            result.put("valid", false);
            result.put("message", "Invalid room type selected");
            return result;
        }

        // Validate number of guests
        int numGuests = reservation.getNumGuests() != null ? reservation.getNumGuests() : 1;
        if (!ValidationUtil.isValidNumGuests(numGuests)) {
            result.put("valid", false);
            result.put("message", ValidationUtil.getErrorMessage("num_guests", null));
            return result;
        }

        // Check room capacity
        if (!roomType.canAccommodate(numGuests)) {
            result.put("valid", false);
            result.put("message", "Selected room type cannot accommodate " + numGuests + " guests");
            return result;
        }

        // Validate dates
        if (reservation.getCheckIn() == null || reservation.getCheckOut() == null) {
            result.put("valid", false);
            result.put("message", "Check-in and check-out dates are required");
            return result;
        }

        if (allowPastCheckIn) {
            if (!reservation.getCheckOut().after(reservation.getCheckIn())) {
                result.put("valid", false);
                result.put("message", "Invalid date range. Check-out must be after check-in.");
                return result;
            }
        } else {
            if (!ValidationUtil.isValidDateRange(reservation.getCheckIn(), reservation.getCheckOut())) {
                result.put("valid", false);
                result.put("message", ValidationUtil.getErrorMessage("date_range", null));
                return result;
            }
        }

        // Calculate nights
        int nights = DateUtil.calculateNights(reservation.getCheckIn(), reservation.getCheckOut());
        if (!ValidationUtil.isValidNumNights(nights)) {
            result.put("valid", false);
            result.put("message", ValidationUtil.getErrorMessage("num_nights", null));
            return result;
        }

        // Check availability
        int available = checkAvailability(reservation.getRoomTypeId(),
                reservation.getCheckIn(), reservation.getCheckOut());
        if (available <= 0) {
            result.put("valid", false);
            result.put("message", "No rooms available for selected dates");
            return result;
        }

        return result;
    }

    @Override
    public boolean cancelReservation(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return false;
        }

        Reservation reservation = getReservation(reservationId);
        if (reservation == null) {
            return false;
        }

        // Cannot cancel checked-in or checked-out reservations
        if (reservation.getStatus() == Reservation.Status.CHECKED_IN ||
            reservation.getStatus() == Reservation.Status.CHECKED_OUT) {
            return false;
        }

        return daoFactory.getReservationDAO().cancel(reservationId.trim());
    }

    @Override
    public boolean deleteReservation(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return false;
        }
        return daoFactory.getReservationDAO().delete(reservationId.trim());
    }

    @Override
    public boolean updateStatus(String reservationId, Reservation.Status status) {
        if (reservationId == null || status == null) {
            return false;
        }

        Reservation reservation = getReservation(reservationId);
        if (reservation == null) {
            return false;
        }

        // Validate status transitions
        Reservation.Status currentStatus = reservation.getStatus();

        // Can't move from cancelled back to active
        if (currentStatus == Reservation.Status.CANCELLED) {
            return false;
        }

        // Can't move from checked out to other statuses
        if (currentStatus == Reservation.Status.CHECKED_OUT && status != Reservation.Status.CHECKED_OUT) {
            return false;
        }

        return daoFactory.getReservationDAO().updateStatus(reservationId, status);
    }

    @Override
    public Bill generateBill(String reservationId) {
        Reservation reservation = getReservation(reservationId);
        if (reservation == null) {
            return null;
        }

        Bill bill = new Bill();
        bill.setReservationId(reservation.getReservationId());
        bill.setGuestName(reservation.getGuestName());
        bill.setRoomTypeName(reservation.getRoomTypeName());
        bill.setCheckIn(reservation.getCheckIn());
        bill.setCheckOut(reservation.getCheckOut());
        bill.setNumNights(reservation.getNumNights());
        bill.setRoomRate(reservation.getRoomRate());
        bill.calculate();
        bill.generateBillId();
        bill.setStatus(reservation.getPaymentStatus().toString());

        return bill;
    }

    @Override
    public List<RoomType> getAllRoomTypes() {
        return daoFactory.getRoomTypeDAO().findAll();
    }

    @Override
    public RoomType getRoomType(Integer roomTypeId) {
        if (roomTypeId == null) {
            return null;
        }
        return daoFactory.getRoomTypeDAO().findById(roomTypeId);
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        int totalReservations = daoFactory.getReservationDAO().count();
        int confirmed = daoFactory.getReservationDAO().countByStatus(Reservation.Status.CONFIRMED);
        int checkedIn = daoFactory.getReservationDAO().countByStatus(Reservation.Status.CHECKED_IN);
        int checkedOut = daoFactory.getReservationDAO().countByStatus(Reservation.Status.CHECKED_OUT);
        int cancelled = daoFactory.getReservationDAO().countByStatus(Reservation.Status.CANCELLED);

        stats.put("totalReservations", totalReservations);
        stats.put("confirmed", confirmed);
        stats.put("checkedIn", checkedIn);
        stats.put("checkedOut", checkedOut);
        stats.put("cancelled", cancelled);
        stats.put("activeReservations", confirmed + checkedIn);

        // Get today's activity
        Map<String, Object> todayActivity = getTodayActivity();
        stats.put("todayCheckIns", todayActivity.get("checkIns"));
        stats.put("todayCheckOuts", todayActivity.get("checkOuts"));

        return stats;
    }

    @Override
    public Map<String, Object> getTodayActivity() {
        Map<String, Object> activity = new HashMap<>();

        Date today = new Date(DateUtil.getToday().getTime());
        Date tomorrow = new Date(DateUtil.getTomorrow().getTime());

        List<Reservation> todaysCheckIns = daoFactory.getReservationDAO().findByDateRange(today, tomorrow);
        List<Reservation> allTodays = new java.util.ArrayList<>();

        int checkIns = 0;
        int checkOuts = 0;

        for (Reservation r : todaysCheckIns) {
            if (DateUtil.isToday(r.getCheckIn())) {
                checkIns++;
            }
            if (DateUtil.isToday(r.getCheckOut())) {
                checkOuts++;
            }
        }

        activity.put("checkIns", checkIns);
        activity.put("checkOuts", checkOuts);

        return activity;
    }

    /**
     * Generate unique reservation ID
     * Format: OVR + YYYYMMDD + 4 digit random number
     */
    private String generateReservationId() {
        String dateStr = DateUtil.formatDate(new java.util.Date()).replace("-", "");
        String prefix = "OVR" + dateStr;

        // Try up to 100 times to find a unique ID
        for (int i = 0; i < 100; i++) {
            String suffix = String.format("%04d", (int) (Math.random() * 10000));
            String reservationId = prefix + suffix;

            if (getReservation(reservationId) == null) {
                return reservationId;
            }
        }

        // Fallback with timestamp
        return prefix + System.currentTimeMillis() % 10000;
    }
}
