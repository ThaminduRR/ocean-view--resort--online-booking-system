package com.oceanview.resort.dao.interfaces;

import com.oceanview.resort.model.RoomType;

import java.util.List;

/**
 * RoomType DAO Interface
 * Defines contract for room type data access operations
 */
public interface RoomTypeDAOInterface {

    /**
     * Find room type by ID
     *
     * @param roomTypeId The room type ID
     * @return RoomType object if found, null otherwise
     */
    RoomType findById(int roomTypeId);

    /**
     * Find room type by name
     *
     * @param typeName The room type name
     * @return RoomType object if found, null otherwise
     */
    RoomType findByTypeName(String typeName);

    /**
     * Get all room types
     *
     * @return List of all room types
     */
    List<RoomType> findAll();

    /**
     * Save new room type
     *
     * @param roomType The room type to save
     * @return true if successful, false otherwise
     */
    boolean save(RoomType roomType);

    /**
     * Update room type
     *
     * @param roomType The room type to update
     * @return true if successful, false otherwise
     */
    boolean update(RoomType roomType);

    /**
     * Delete room type
     *
     * @param roomTypeId The room type ID to delete
     * @return true if successful, false otherwise
     */
    boolean delete(int roomTypeId);

    /**
     * Get total number of rooms (sum of all room types)
     *
     * @return Total rooms
     */
    int getTotalRooms();
}
