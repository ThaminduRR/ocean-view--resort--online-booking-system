package com.oceanview.resort.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Reservation Model Class
 * Represents a room reservation at Ocean View Resort
 */
public class Reservation {

    // Reservation Status
    public enum Status {
        PENDING,
        CONFIRMED,
        CHECKED_IN,
        CHECKED_OUT,
        CANCELLED
    }

    // Payment Status
    public enum PaymentStatus {
        PENDING,
        PAID,
        REFUNDED
    }

    private String reservationId;
    private Integer userId;
    private String guestName;
    private String guestEmail;
    private String address;
    private String contactNumber;
    private Integer roomTypeId;
    private String roomTypeName; // Not in DB, populated by JOIN
    private Date checkIn;
    private Date checkOut;
    private Integer numNights;
    private Integer numGuests;
    private Double roomRate;
    private Double totalAmount;
    private Status status;
    private String specialRequests;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Integer createdBy;
    private String createdByUsername; // Not in DB, populated by JOIN

    // Default constructor
    public Reservation() {
        this.numGuests = 1;
        this.status = Status.CONFIRMED;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    // Constructor for creating new reservation
    public Reservation(String guestName, String address, String contactNumber,
                       Integer roomTypeId, Date checkIn, Date checkOut,
                       Integer numGuests) {
        this.guestName = guestName;
        this.address = address;
        this.contactNumber = contactNumber;
        this.roomTypeId = roomTypeId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numGuests = numGuests != null ? numGuests : 1;
        this.status = Status.CONFIRMED;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    // Getters and Setters

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public Integer getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(Integer roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

    public String getRoomTypeName() {
        return roomTypeName;
    }

    public void setRoomTypeName(String roomTypeName) {
        this.roomTypeName = roomTypeName;
    }

    public Date getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(Date checkIn) {
        this.checkIn = checkIn;
    }

    public Date getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(Date checkOut) {
        this.checkOut = checkOut;
    }

    public Integer getNumNights() {
        return numNights;
    }

    public void setNumNights(Integer numNights) {
        this.numNights = numNights;
    }

    public Integer getNumGuests() {
        return numGuests;
    }

    public void setNumGuests(Integer numGuests) {
        this.numGuests = numGuests != null ? numGuests : 1;
    }

    public Double getRoomRate() {
        return roomRate;
    }

    public void setRoomRate(Double roomRate) {
        this.roomRate = roomRate;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setStatusFromString(String statusStr) {
        if (statusStr != null) {
            this.status = Status.valueOf(statusStr.toUpperCase());
        }
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setPaymentStatusFromString(String statusStr) {
        if (statusStr != null) {
            this.paymentStatus = PaymentStatus.valueOf(statusStr.toUpperCase());
        }
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public void setCreatedByUsername(String createdByUsername) {
        this.createdByUsername = createdByUsername;
    }

    // Utility methods

    /**
     * Check if reservation is confirmed
     */
    public boolean isConfirmed() {
        return this.status == Status.CONFIRMED;
    }

    /**
     * Check if reservation is checked in
     */
    public boolean isCheckedIn() {
        return this.status == Status.CHECKED_IN;
    }

    /**
     * Check if reservation is checked out
     */
    public boolean isCheckedOut() {
        return this.status == Status.CHECKED_OUT;
    }

    /**
     * Check if reservation is cancelled
     */
    public boolean isCancelled() {
        return this.status == Status.CANCELLED;
    }

    /**
     * Check if reservation is active (confirmed or checked in)
     */
    public boolean isActive() {
        return this.status == Status.CONFIRMED || this.status == Status.CHECKED_IN;
    }

    /**
     * Check if payment is completed
     */
    public boolean isPaid() {
        return this.paymentStatus == PaymentStatus.PAID;
    }

    /**
     * Calculate total amount from room rate and nights
     */
    public void calculateTotal() {
        if (this.roomRate != null && this.numNights != null) {
            this.totalAmount = this.roomRate * this.numNights;
        }
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId='" + reservationId + '\'' +
                ", guestName='" + guestName + '\'' +
                ", contactNumber='" + contactNumber + '\'' +
                ", roomTypeName='" + roomTypeName + '\'' +
                ", checkIn=" + checkIn +
                ", checkOut=" + checkOut +
                ", numNights=" + numNights +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", paymentStatus=" + paymentStatus +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Reservation that = (Reservation) o;

        return reservationId != null ? reservationId.equals(that.reservationId) : that.reservationId == null;
    }

    @Override
    public int hashCode() {
        return reservationId != null ? reservationId.hashCode() : 0;
    }
}
