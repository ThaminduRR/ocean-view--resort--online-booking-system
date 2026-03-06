package com.oceanview.resort.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BillTest {

    @Test
    public void calculate_computesSubtotalTaxAndTotal() {
        Bill bill = new Bill();
        bill.setRoomRate(10000.0);
        bill.setNumNights(2);

        bill.calculate();

        assertEquals(20000.0, bill.getSubtotal(), 0.001);
        assertEquals(2000.0, bill.getTaxAmount(), 0.001);
        assertEquals(22000.0, bill.getTotal(), 0.001);
    }

    @Test
    public void applyDiscountPercentage_reducesTotal() {
        Bill bill = new Bill();
        bill.setRoomRate(5000.0);
        bill.setNumNights(2);
        bill.calculate();

        bill.applyDiscountPercentage(10);

        assertEquals(10000.0, bill.getSubtotal(), 0.001);
        assertEquals(1000.0, bill.getTaxAmount(), 0.001);
        assertEquals(1000.0, bill.getDiscount(), 0.001);
        assertEquals(10000.0, bill.getTotal(), 0.001);
    }
}
