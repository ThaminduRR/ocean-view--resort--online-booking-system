package com.oceanview.resort.model;

import java.sql.Timestamp;

/**
 * RoomType Model Class
 * Represents a type of room at Ocean View Resort
 */
public class RoomType {

    private Integer roomTypeId;
    private String typeName;
    private String description;
    private Double ratePerNight;
    private Integer maxOccupancy;
    private Integer totalRooms;
    private String amenities;
    private Timestamp createdAt;

    // Default constructor
    public RoomType() {
        this.maxOccupancy = 2;
        this.totalRooms = 10;
    }

    // Constructor for creating new room type
    public RoomType(String typeName, String description, Double ratePerNight,
                    Integer maxOccupancy, Integer totalRooms, String amenities) {
        this.typeName = typeName;
        this.description = description;
        this.ratePerNight = ratePerNight;
        this.maxOccupancy = maxOccupancy != null ? maxOccupancy : 2;
        this.totalRooms = totalRooms != null ? totalRooms : 10;
        this.amenities = amenities;
    }

    // Getters and Setters

    public Integer getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(Integer roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getRatePerNight() {
        return ratePerNight;
    }

    public void setRatePerNight(Double ratePerNight) {
        this.ratePerNight = ratePerNight;
    }

    public Integer getMaxOccupancy() {
        return maxOccupancy;
    }

    public void setMaxOccupancy(Integer maxOccupancy) {
        this.maxOccupancy = maxOccupancy != null ? maxOccupancy : 2;
    }

    public Integer getTotalRooms() {
        return totalRooms;
    }

    public void setTotalRooms(Integer totalRooms) {
        this.totalRooms = totalRooms != null ? totalRooms : 10;
    }

    public String getAmenities() {
        return amenities;
    }

    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // Utility methods

    /**
     * Get formatted rate as currency string
     */
    public String getFormattedRate() {
        if (ratePerNight == null) {
            return "LKR 0.00";
        }
        return String.format("LKR %,.2f", ratePerNight);
    }

    /**
     * Check if room type can accommodate specified number of guests
     */
    public boolean canAccommodate(int numGuests) {
        return this.maxOccupancy != null && this.maxOccupancy >= numGuests;
    }

    /**
     * Calculate total cost for specified number of nights
     */
    public double calculateCost(int nights) {
        if (ratePerNight == null || nights <= 0) {
            return 0;
        }
        return ratePerNight * nights;
    }

    @Override
    public String toString() {
        return "RoomType{" +
                "roomTypeId=" + roomTypeId +
                ", typeName='" + typeName + '\'' +
                ", ratePerNight=" + ratePerNight +
                ", maxOccupancy=" + maxOccupancy +
                ", totalRooms=" + totalRooms +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        RoomType roomType = (RoomType) o;

        return roomTypeId != null ? roomTypeId.equals(roomType.roomTypeId) : roomType.roomTypeId == null;
    }

    @Override
    public int hashCode() {
        return roomTypeId != null ? roomTypeId.hashCode() : 0;
    }
}
