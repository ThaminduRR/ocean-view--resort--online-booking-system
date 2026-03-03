package com.oceanview.resort.service.interfaces;

import com.oceanview.resort.model.Bill;
import com.oceanview.resort.model.Reservation;
import com.oceanview.resort.model.RoomType;

import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Reservation Service Interface
 * Defines contract for reservation business logic
 */
public interface ReservationServiceInterface {

    /**
     * Create a new reservation
     *
     * @param reservation The reservation to create
     * @return Created reservation with generated ID, or null if failed
     */
    Reservation createReservation(Reservation reservation);

    /**
     * Update existing reservation
     *
     * @param reservation The reservation to update
     * @return true if successful
     */
    boolean updateReservation(Reservation reservation);

    /**
     * Get reservation by ID
     *
     * @param reservationId The reservation ID
     * @return Reservation object or null
     */
    Reservation getReservation(String reservationId);

    /**
     * Get all reservations
     *
     * @return List of all reservations
     */
    List<Reservation> getAllReservations();

    /**
     * Search reservations by guest name
     *
     * @param guestName The guest name to search
     * @return List of matching reservations
     */
    List<Reservation> searchByGuestName(String guestName);

    /**
     * Search reservations by contact number
     *
     * @param contactNumber The contact number
     * @return List of matching reservations
     */
    List<Reservation> searchByContactNumber(String contactNumber);

    /**
     * Get reservations by status
     *
     * @param status The reservation status
     * @return List of reservations
     */
    List<Reservation> getReservationsByStatus(Reservation.Status status);

    /**
     * Get reservations for a date range
     *
     * @param startDate Start date
     * @param endDate End date
     * @return List of reservations
     */
    List<Reservation> getReservationsByDateRange(Date startDate, Date endDate);

    /**
     * Check room availability
     *
     * @param roomTypeId The room type ID
     * @param checkIn Check-in date
     * @param checkOut Check-out date
     * @return Number of available rooms
     */
    int checkAvailability(Integer roomTypeId, Date checkIn, Date checkOut);

    /**
     * Check if reservation can be created
     *
     * @param reservation The reservation to validate
     * @return Map with "valid" boolean and "message" string
     */
    Map<String, Object> validateReservation(Reservation reservation);

    /**
     * Cancel reservation
     *
     * @param reservationId The reservation ID
     * @return true if cancelled successfully
     */
    boolean cancelReservation(String reservationId);

    /**
     * Delete reservation permanently
     *
     * @param reservationId The reservation ID
     * @return true if deleted successfully
     */
    boolean deleteReservation(String reservationId);

    /**
     * Update reservation status
     *
     * @param reservationId The reservation ID
     * @param status The new status
     * @return true if updated successfully
     */
    boolean updateStatus(String reservationId, Reservation.Status status);

    /**
     * Generate bill for reservation
     *
     * @param reservationId The reservation ID
     * @return Bill object
     */
    Bill generateBill(String reservationId);

    /**
     * Get all room types
     *
     * @return List of room types
     */
    List<RoomType> getAllRoomTypes();

    /**
     * Get room type by ID
     *
     * @param roomTypeId The room type ID
     * @return RoomType object
     */
    RoomType getRoomType(Integer roomTypeId);

    /**
     * Get dashboard statistics
     *
     * @return Map with statistics
     */
    Map<String, Object> getDashboardStats();

    /**
     * Get today's activity
     *
     * @return Map with today's check-ins and check-outs
     */
    Map<String, Object> getTodayActivity();
}
