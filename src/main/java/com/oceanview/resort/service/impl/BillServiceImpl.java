package com.oceanview.resort.service.impl;

import com.oceanview.resort.factory.DAOFactory;
import com.oceanview.resort.model.Bill;
import com.oceanview.resort.model.Reservation;
import com.oceanview.resort.service.interfaces.BillServiceInterface;

/**
 * Bill Service Implementation
 * Implements business logic for billing operations
 */
public class BillServiceImpl implements BillServiceInterface {

    private final DAOFactory daoFactory;

    public BillServiceImpl() {
        this.daoFactory = DAOFactory.getInstance();
    }

    public BillServiceImpl(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    @Override
    public Bill generateBill(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return null;
        }

        Reservation reservation = daoFactory.getReservationDAO().findById(reservationId.trim());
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
        bill.setTaxRate(Bill.DEFAULT_TAX_RATE);
        bill.setStatus(reservation.getPaymentStatus().toString());

        // Calculate bill
        bill.calculate();
        bill.generateBillId();

        return bill;
    }

    @Override
    public double calculateTotal(double subtotal, double taxRate) {
        return subtotal + (subtotal * taxRate);
    }

    @Override
    public void applyDiscount(Bill bill, double discountPercentage) {
        if (bill == null || discountPercentage <= 0 || discountPercentage > 100) {
            return;
        }

        bill.applyDiscountPercentage(discountPercentage);
    }
}
