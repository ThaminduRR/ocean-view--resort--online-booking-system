package com.oceanview.resort.dao.impl;

import com.oceanview.resort.config.DBConnection;
import com.oceanview.resort.dao.interfaces.RoomTypeDAOInterface;
import com.oceanview.resort.model.RoomType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomType DAO Implementation
 * Implements data access operations for RoomType entity
 */
public class RoomTypeDAOImpl implements RoomTypeDAOInterface {

    // SQL Queries
    private static final String FIND_BY_ID =
        "SELECT room_type_id, type_name, description, rate_per_night, max_occupancy, total_rooms, amenities, created_at " +
        "FROM room_types WHERE room_type_id = ?";

    private static final String FIND_BY_TYPE_NAME =
        "SELECT room_type_id, type_name, description, rate_per_night, max_occupancy, total_rooms, amenities, created_at " +
        "FROM room_types WHERE type_name = ?";

    private static final String FIND_ALL =
        "SELECT room_type_id, type_name, description, rate_per_night, max_occupancy, total_rooms, amenities, created_at " +
        "FROM room_types ORDER BY rate_per_night ASC";

    private static final String INSERT_ROOM_TYPE =
        "INSERT INTO room_types (type_name, description, rate_per_night, max_occupancy, total_rooms, amenities) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_ROOM_TYPE =
        "UPDATE room_types SET type_name = ?, description = ?, rate_per_night = ?, " +
        "max_occupancy = ?, total_rooms = ?, amenities = ? WHERE room_type_id = ?";

    private static final String DELETE_ROOM_TYPE =
        "DELETE FROM room_types WHERE room_type_id = ?";

    private static final String GET_TOTAL_ROOMS =
        "SELECT SUM(total_rooms) FROM room_types";

    /**
     * Map ResultSet to RoomType object
     */
    private RoomType mapResultSetToRoomType(ResultSet rs) throws SQLException {
        RoomType roomType = new RoomType();
        roomType.setRoomTypeId(rs.getInt("room_type_id"));
        roomType.setTypeName(rs.getString("type_name"));
        roomType.setDescription(rs.getString("description"));
        roomType.setRatePerNight(rs.getObject("rate_per_night", Double.class));
        roomType.setMaxOccupancy(rs.getObject("max_occupancy", Integer.class));
        roomType.setTotalRooms(rs.getObject("total_rooms", Integer.class));
        roomType.setAmenities(rs.getString("amenities"));
        roomType.setCreatedAt(rs.getTimestamp("created_at"));
        return roomType;
    }

    @Override
    public RoomType findById(int roomTypeId) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setInt(1, roomTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoomType(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding room type by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public RoomType findByTypeName(String typeName) {
        if (typeName == null || typeName.trim().isEmpty()) {
            return null;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_TYPE_NAME)) {

            ps.setString(1, typeName.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoomType(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding room type by name: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<RoomType> findAll() {
        List<RoomType> roomTypes = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                roomTypes.add(mapResultSetToRoomType(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all room types: " + e.getMessage());
        }
        return roomTypes;
    }

    @Override
    public boolean save(RoomType roomType) {
        if (roomType == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_ROOM_TYPE, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, roomType.getTypeName());
            ps.setString(2, roomType.getDescription());
            ps.setDouble(3, roomType.getRatePerNight());
            ps.setInt(4, roomType.getMaxOccupancy());
            ps.setInt(5, roomType.getTotalRooms());
            ps.setString(6, roomType.getAmenities());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        roomType.setRoomTypeId(generatedKeys.getInt(1));
                    }
                }
                conn.commit();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error saving room type: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean update(RoomType roomType) {
        if (roomType == null || roomType.getRoomTypeId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_ROOM_TYPE)) {

            ps.setString(1, roomType.getTypeName());
            ps.setString(2, roomType.getDescription());
            ps.setDouble(3, roomType.getRatePerNight());
            ps.setInt(4, roomType.getMaxOccupancy());
            ps.setInt(5, roomType.getTotalRooms());
            ps.setString(6, roomType.getAmenities());
            ps.setInt(7, roomType.getRoomTypeId());

            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating room type: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean delete(int roomTypeId) {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_ROOM_TYPE)) {

            ps.setInt(1, roomTypeId);
            int rows = ps.executeUpdate();
            conn.commit();

            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting room type: " + e.getMessage());
            try {
                DBConnection.getInstance().getConnection().rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back: " + ex.getMessage());
            }
        }
        return false;
    }

    @Override
    public int getTotalRooms() {
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_TOTAL_ROOMS);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total rooms: " + e.getMessage());
        }
        return 0;
    }
}
