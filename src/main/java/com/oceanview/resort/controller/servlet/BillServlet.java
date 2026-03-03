package com.oceanview.resort.controller.servlet;

import com.oceanview.resort.model.Bill;
import com.oceanview.resort.model.Reservation;
import com.oceanview.resort.service.impl.BillServiceImpl;
import com.oceanview.resort.service.impl.ReservationServiceImpl;
import com.oceanview.resort.service.interfaces.BillServiceInterface;
import com.oceanview.resort.service.interfaces.ReservationServiceInterface;
import com.oceanview.resort.util.SessionUtil;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Bill Servlet
 * Handles billing operations for reservations
 *
 * SERVLET: Implements Controller pattern for billing
 * Calculates and displays bills for reservations
 */
@WebServlet("/bill")
public class BillServlet extends HttpServlet {

    private BillServiceInterface billService;
    private ReservationServiceInterface reservationService;

    @Override
    public void init() throws ServletException {
        billService = new BillServiceImpl();
        reservationService = new ReservationServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("reservationId");

        if (reservationId == null || reservationId.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/reservations?action=list");
            return;
        }

        // Get reservation
        Reservation reservation = reservationService.getReservation(reservationId);
        if (reservation == null) {
            request.setAttribute("error", "Reservation not found");
            response.sendRedirect(request.getContextPath() + "/reservations?action=list");
            return;
        }

        // Generate bill
        Bill bill = billService.generateBill(reservationId);

        request.setAttribute("reservation", reservation);
        request.setAttribute("bill", bill);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/bill/view-bill.jsp");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("print".equals(action)) {
            printBill(request, response);
        } else {
            doGet(request, response);
        }
    }

    /**
     * Handle print bill request
     */
    private void printBill(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reservationId = request.getParameter("reservationId");

        if (reservationId != null) {
            request.setAttribute("reservationId", reservationId);
            request.setAttribute("print", true);
        }

        doGet(request, response);
    }
}
