package com.oceanview.resort.dao.impl;

import com.oceanview.resort.config.DBConnection;
import com.oceanview.resort.dao.interfaces.ReservationDAOInterface;
import com.oceanview.resort.model.Reservation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Reservation DAO Implementation
 * Implements data access operations for Reservation entity
 *
 * DESIGN PATTERN: DAO Implementation
 * Provides JDBC implementation for Reservation data access
 */
public class ReservationDAOImpl implements ReservationDAOInterface {

    // SQL Queries
    private static final String INSERT_RESERVATION =
        "INSERT INTO reservations (reservation_id, user_id, guest_name, guest_email, address, contact_number, " +
        "room_type_id, check_in, check_out, num_nights, num_guests, room_rate, total_amount, status, " +
        "special_requests, payment_status, payment_method, created_by) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_RESERVATION =
        "UPDATE reservations SET guest_name = ?, guest_email = ?, address = ?, contact_number = ?, " +
        "room_type_id = ?, check_in = ?, check_out = ?, num_nights = ?, num_guests = ?, " +
        "room_rate = ?, total_amount = ?, status = ?, special_requests = ?, payment_status = ? " +
        "WHERE reservation_id = ?";

    private static final String FIND_BY_ID =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.reservation_id = ?";

    private static final String FIND_ALL =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "ORDER BY r.created_at DESC";

    private static final String FIND_BY_GUEST_NAME =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.guest_name LIKE ? " +
        "ORDER BY r.created_at DESC";

    private static final String FIND_BY_CONTACT_NUMBER =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.contact_number = ? " +
        "ORDER BY r.created_at DESC";

    private static final String FIND_BY_STATUS =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.status = ? " +
        "ORDER BY r.check_in ASC";

    private static final String FIND_BY_DATE_RANGE =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.check_in >= ? AND r.check_in <= ? " +
        "ORDER BY r.check_in ASC";

    private static final String FIND_CONFLICTING =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.room_type_id = ? " +
        "AND r.status IN ('CONFIRMED', 'CHECKED_IN') " +
        "AND ((r.check_in <= ? AND r.check_out >= ?) OR " +
        "     (r.check_in >= ? AND r.check_in < ?) OR " +
        "     (r.check_out > ? AND r.check_out <= ?))";

    private static final String UPDATE_STATUS =
        "UPDATE reservations SET status = ?, updated_at = NOW() WHERE reservation_id = ?";

    private static final String CANCEL_RESERVATION =
        "UPDATE reservations SET status = 'CANCELLED', updated_at = NOW() WHERE reservation_id = ?";

    private static final String DELETE_RESERVATION =
        "DELETE FROM reservations WHERE reservation_id = ?";

    private static final String CHECK_AVAILABILITY =
        "SELECT rt.total_rooms - COUNT(r.reservation_id) as available " +
        "FROM room_types rt " +
        "LEFT JOIN reservations r ON rt.room_type_id = r.room_type_id " +
        "    AND r.status IN ('CONFIRMED', 'CHECKED_IN') " +
        "    AND ((r.check_in <= ? AND r.check_out >= ?) OR " +
        "         (r.check_in >= ? AND r.check_in < ?) OR " +
        "         (r.check_out > ? AND r.check_out <= ?)) " +
        "WHERE rt.room_type_id = ? " +
        "GROUP BY rt.total_rooms";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM reservations";

    private static final String COUNT_BY_STATUS =
        "SELECT COUNT(*) FROM reservations WHERE status = ?";

    private static final String FIND_BY_CREATED_BY =
        "SELECT r.*, rt.type_name as room_type_name, u.username as created_by_username " +
        "FROM reservations r " +
        "LEFT JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
        "LEFT JOIN users u ON r.created_by = u.user_id " +
        "WHERE r.created_by = ? " +
        "ORDER BY r.created_at DESC";

    /**
     * Map ResultSet to Reservation object
     */
    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation();
        reservation.setReservationId(rs.getString("reservation_id"));
        reservation.setUserId(rs.getObject("user_id", Integer.class));
        reservation.setGuestName(rs.getString("guest_name"));
        reservation.setGuestEmail(rs.getString("guest_email"));
        reservation.setAddress(rs.getString("address"));
        reservation.setContactNumber(rs.getString("contact_number"));
        reservation.setRoomTypeId(rs.getObject("room_type_id", Integer.class));
        reservation.setRoomTypeName(rs.getString("room_type_name"));
        reservation.setCheckIn(rs.getDate("check_in"));
        reservation.setCheckOut(rs.getDate("check_out"));
        reservation.setNumNights(rs.getObject("num_nights", Integer.class));
        reservation.setNumGuests(rs.getObject("num_guests", Integer.class));
        reservation.setRoomRate(rs.getObject("room_rate", Double.class));
        reservation.setTotalAmount(rs.getObject("total_amount", Double.class));
        reservation.setStatusFromString(rs.getString("status"));
        reservation.setSpecialRequests(rs.getString("special_requests"));
        reservation.setPaymentStatusFromString(rs.getString("payment_status"));
        reservation.setPaymentMethod(rs.getString("payment_method"));
        reservation.setCreatedAt(rs.getTimestamp("created_at"));
        reservation.setUpdatedAt(rs.getTimestamp("updated_at"));
        reservation.setCreatedBy(rs.getObject("created_by", Integer.class));
        reservation.setCreatedByUsername(rs.getString("created_by_username"));
        return reservation;
    }

    @Override
    public boolean save(Reservation reservation) {
        if (reservation == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_RESERVATION)) {

            ps.setString(1, reservation.getReservationId());
            ps.setObject(2, reservation.getUserId());
            ps.setString(3, reservation.getGuestName());
            ps.setString(4, reservation.getGuestEmail());
            ps.setString(5, reservation.getAddress());
            ps.setString(6, reservation.getContactNumber());
            ps.setObject(7, reservation.getRoomTypeId());
            ps.setDate(8, reservation.getCheckIn());
            ps.setDate(9, reservation.getCheckOut());
            ps.setObject(10, reservation.getNumNights());
            ps.setObject(11, reservation.getNumGuests());
            ps.setObject(12, reservation.getRoomRate());
            ps.setObject(13, reservation.getTotalAmount());
            ps.setString(14, reservation.getStatus().toString());
            ps.setString(15, reservation.getSpecialRequests());
            ps.setString(16, reservation.getPaymentStatus().toString());
            ps.setString(17, reservation.getPaymentMethod());
            ps.setObject(18, reservation.getCreatedBy());

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error saving reservation: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean update(Reservation reservation) {
        if (reservation == null || reservation.getReservationId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_RESERVATION)) {

            ps.setString(1, reservation.getGuestName());
            ps.setString(2, reservation.getGuestEmail());
            ps.setString(3, reservation.getAddress());
            ps.setString(4, reservation.getContactNumber());
            ps.setObject(5, reservation.getRoomTypeId());
            ps.setDate(6, reservation.getCheckIn());
            ps.setDate(7, reservation.getCheckOut());
            ps.setObject(8, reservation.getNumNights());
            ps.setObject(9, reservation.getNumGuests());
            ps.setObject(10, reservation.getRoomRate());
            ps.setObject(11, reservation.getTotalAmount());
            ps.setString(12, reservation.getStatus().toString());
            ps.setString(13, reservation.getSpecialRequests());
            ps.setString(14, reservation.getPaymentStatus().toString());
            ps.setString(15, reservation.getReservationId());

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reservation: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public Reservation findById(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return null;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setString(1, reservationId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReservation(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding reservation by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all reservations: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> findByGuestName(String guestName) {
        if (guestName == null || guestName.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_GUEST_NAME)) {

            ps.setString(1, "%" + guestName.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding reservations by guest name: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> findByContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_CONTACT_NUMBER)) {

            ps.setString(1, contactNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding reservations by contact number: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> findByStatus(Reservation.Status status) {
        if (status == null) {
            return new ArrayList<>();
        }

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_STATUS)) {

            ps.setString(1, status.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding reservations by status: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> findByDateRange(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return new ArrayList<>();
        }

        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_DATE_RANGE)) {

            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding reservations by date range: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public List<Reservation> findConflictingReservations(Integer roomTypeId, Date checkIn, Date checkOut) {
        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_CONFLICTING)) {

            ps.setInt(1, roomTypeId);
            ps.setDate(2, new java.sql.Date(checkIn.getTime()));
            ps.setDate(3, new java.sql.Date(checkOut.getTime()));
            ps.setDate(4, new java.sql.Date(checkIn.getTime()));
            ps.setDate(5, new java.sql.Date(checkOut.getTime()));
            ps.setDate(6, new java.sql.Date(checkIn.getTime()));
            ps.setDate(7, new java.sql.Date(checkOut.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding conflicting reservations: " + e.getMessage());
        }
        return reservations;
    }

    @Override
    public boolean updateStatus(String reservationId, Reservation.Status status) {
        if (reservationId == null || status == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status.toString());
            ps.setString(2, reservationId);

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reservation status: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean cancel(String reservationId) {
        if (reservationId == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(CANCEL_RESERVATION)) {

            ps.setString(1, reservationId);

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error cancelling reservation: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(String reservationId) {
        if (reservationId == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_RESERVATION)) {

            ps.setString(1, reservationId);

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting reservation: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public int checkAvailability(Integer roomTypeId, Date checkIn, Date checkOut) {
        if (roomTypeId == null || checkIn == null || checkOut == null) {
            return 0;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(CHECK_AVAILABILITY)) {

            Date sqlCheckIn = new java.sql.Date(checkIn.getTime());
            Date sqlCheckOut = new java.sql.Date(checkOut.getTime());

            ps.setDate(1, sqlCheckOut);
            ps.setDate(2, sqlCheckIn);
            ps.setDate(3, sqlCheckOut);
            ps.setDate(4, sqlCheckIn);
            ps.setDate(5, sqlCheckOut);
            ps.setDate(6, sqlCheckIn);
            ps.setInt(7, roomTypeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking availability: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public int count() {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting reservations: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public int countByStatus(Reservation.Status status) {
        if (status == null) {
            return 0;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_BY_STATUS)) {

            ps.setString(1, status.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error counting reservations by status: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<Reservation> findByCreatedBy(int userId) {
        List<Reservation> reservations = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_CREATED_BY)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapResultSetToReservation(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding reservations by creator: " + e.getMessage());
        }
        return reservations;
    }
}
