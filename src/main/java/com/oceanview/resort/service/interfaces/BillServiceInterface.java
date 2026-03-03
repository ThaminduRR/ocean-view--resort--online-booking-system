package com.oceanview.resort.service.interfaces;

import com.oceanview.resort.model.Bill;

/**
 * Bill Service Interface
 * Defines contract for billing operations
 */
public interface BillServiceInterface {

    /**
     * Generate bill for a reservation
     *
     * @param reservationId The reservation ID
     * @return Bill object
     */
    Bill generateBill(String reservationId);

    /**
     * Calculate total with tax
     *
     * @param subtotal The subtotal amount
     * @param taxRate The tax rate (e.g., 0.10 for 10%)
     * @return Total amount including tax
     */
    double calculateTotal(double subtotal, double taxRate);

    /**
     * Apply discount to bill
     *
     * @param bill The bill to apply discount to
     * @param discountPercentage The discount percentage (0-100)
     */
    void applyDiscount(Bill bill, double discountPercentage);
}
