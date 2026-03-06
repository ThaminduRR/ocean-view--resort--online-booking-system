package com.oceanview.resort.service.impl;

import com.oceanview.resort.dao.interfaces.ReservationDAOInterface;
import com.oceanview.resort.factory.DAOFactory;
import com.oceanview.resort.model.Bill;
import com.oceanview.resort.model.Reservation;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

public class BillServiceImplTest {

    private DAOFactory daoFactory;
    private ReservationDAOInterface reservationDAO;
    private BillServiceImpl billService;

    @Before
    public void setUp() {
        daoFactory = Mockito.mock(DAOFactory.class);
        reservationDAO = Mockito.mock(ReservationDAOInterface.class);
        when(daoFactory.getReservationDAO()).thenReturn(reservationDAO);
        billService = new BillServiceImpl(daoFactory);
    }

    @Test
    public void generateBill_returnsCalculatedBill_whenReservationExists() {
        Reservation reservation = new Reservation();
        reservation.setReservationId("OVR202603050001");
        reservation.setGuestName("Kamal Silva");
        reservation.setRoomTypeName("Deluxe");
        reservation.setNumNights(3);
        reservation.setRoomRate(8000.0);
        reservation.setPaymentStatus(Reservation.PaymentStatus.PENDING);

        when(reservationDAO.findById("OVR202603050001")).thenReturn(reservation);

        Bill bill = billService.generateBill("OVR202603050001");

        assertNotNull(bill);
        assertEquals(24000.0, bill.getSubtotal(), 0.001);
        assertEquals(2400.0, bill.getTaxAmount(), 0.001);
        assertEquals(26400.0, bill.getTotal(), 0.001);
    }

    @Test
    public void generateBill_returnsNull_whenReservationMissing() {
        when(reservationDAO.findById("MISSING")).thenReturn(null);
        assertNull(billService.generateBill("MISSING"));
    }
}
