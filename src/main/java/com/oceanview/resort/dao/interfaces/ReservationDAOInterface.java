package com.oceanview.resort.dao.interfaces;

import com.oceanview.resort.model.Reservation;

import java.sql.Date;
import java.util.List;

/**
 * Reservation DAO Interface
 * Defines contract for reservation data access operations
 */
public interface ReservationDAOInterface {

    boolean save(Reservation reservation);

    boolean update(Reservation reservation);

    Reservation findById(String reservationId);

    List<Reservation> findAll();

    List<Reservation> findByGuestName(String guestName);

    List<Reservation> findByContactNumber(String contactNumber);

    List<Reservation> findByStatus(Reservation.Status status);

    List<Reservation> findByDateRange(Date startDate, Date endDate);

    List<Reservation> findConflictingReservations(Integer roomTypeId, Date checkIn, Date checkOut);

    boolean updateStatus(String reservationId, Reservation.Status status);

    boolean cancel(String reservationId);

    boolean delete(String reservationId);

    int checkAvailability(Integer roomTypeId, Date checkIn, Date checkOut);

    int count();

    int countByStatus(Reservation.Status status);

    List<Reservation> findByCreatedBy(int userId);
}
