package com.oceanview.resort.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Bill Model Class
 * Represents a billing record for a reservation
 */
public class Bill {

    private String billId;
    private String reservationId;
    private String guestName;
    private String roomTypeName;
    private Date checkIn;
    private Date checkOut;
    private Integer numNights;
    private Double roomRate;
    private Double subtotal;
    private Double taxRate;
    private Double taxAmount;
    private Double discount;
    private Double total;
    private String status;
    private Timestamp generatedAt;
    private Integer generatedBy;

    // Tax rate (10% for Sri Lanka)
    public static final double DEFAULT_TAX_RATE = 0.10;

    // Default constructor
    public Bill() {
        this.taxRate = DEFAULT_TAX_RATE;
        this.status = "PENDING";
    }

    // Constructor for creating bill from reservation
    public Bill(String reservationId, String guestName, String roomTypeName,
                Date checkIn, Date checkOut, Integer numNights, Double roomRate) {
        this();
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomTypeName = roomTypeName;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numNights = numNights;
        this.roomRate = roomRate;
        calculate();
    }

    // Getters and Setters

    public String getBillId() {
        return billId;
    }

    public void setBillId(String billId) {
        this.billId = billId;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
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

    public Double getRoomRate() {
        return roomRate;
    }

    public void setRoomRate(Double roomRate) {
        this.roomRate = roomRate;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Double getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(Double taxRate) {
        this.taxRate = taxRate != null ? taxRate : DEFAULT_TAX_RATE;
    }

    public Double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(Double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount != null ? discount : 0.0;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Timestamp generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Integer getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(Integer generatedBy) {
        this.generatedBy = generatedBy;
    }

    // Utility methods

    /**
     * Calculate subtotal, tax, and total
     */
    public void calculate() {
        // Calculate subtotal (room rate × nights)
        if (roomRate != null && numNights != null) {
            this.subtotal = roomRate * numNights;
        } else {
            this.subtotal = 0.0;
        }

        // Calculate tax amount
        this.taxAmount = subtotal * (taxRate != null ? taxRate : DEFAULT_TAX_RATE);

        // Set discount if not set
        if (discount == null) {
            discount = 0.0;
        }

        // Calculate total
        this.total = subtotal + taxAmount - discount;
    }

    /**
     * Apply discount percentage
     */
    public void applyDiscountPercentage(double percentage) {
        if (percentage > 0 && percentage <= 100) {
            this.discount = subtotal * (percentage / 100.0);
            calculate();
        }
    }

    /**
     * Apply fixed discount amount
     */
    public void applyDiscount(double amount) {
        if (amount > 0 && amount <= subtotal) {
            this.discount = amount;
            calculate();
        }
    }

    /**
     * Get formatted subtotal
     */
    public String getFormattedSubtotal() {
        return formatCurrency(subtotal);
    }

    /**
     * Get formatted tax amount
     */
    public String getFormattedTaxAmount() {
        return formatCurrency(taxAmount);
    }

    /**
     * Get formatted discount
     */
    public String getFormattedDiscount() {
        return formatCurrency(discount);
    }

    /**
     * Get formatted total
     */
    public String getFormattedTotal() {
        return formatCurrency(total);
    }

    /**
     * Get formatted room rate
     */
    public String getFormattedRoomRate() {
        return formatCurrency(roomRate);
    }

    /**
     * Format amount as Sri Lankan Rupees
     */
    private String formatCurrency(Double amount) {
        if (amount == null) {
            return "LKR 0.00";
        }
        return String.format("LKR %,.2f", amount);
    }

    /**
     * Generate bill ID
     */
    public void generateBillId() {
        this.billId = "BILL-" + reservationId;
    }

    @Override
    public String toString() {
        return "Bill{" +
                "billId='" + billId + '\'' +
                ", reservationId='" + reservationId + '\'' +
                ", guestName='" + guestName + '\'' +
                ", roomTypeName='" + roomTypeName + '\'' +
                ", numNights=" + numNights +
                ", subtotal=" + subtotal +
                ", taxAmount=" + taxAmount +
                ", discount=" + discount +
                ", total=" + total +
                ", status='" + status + '\'' +
                '}';
    }
}
