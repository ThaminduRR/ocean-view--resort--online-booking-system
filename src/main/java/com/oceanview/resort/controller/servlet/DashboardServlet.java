package com.oceanview.resort.controller.servlet;

import com.oceanview.resort.model.Reservation;
import com.oceanview.resort.service.impl.ReservationServiceImpl;
import com.oceanview.resort.service.interfaces.ReservationServiceInterface;
import com.oceanview.resort.util.SessionUtil;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Dashboard Servlet
 * Handles main dashboard page
 *
 * SERVLET: Displays dashboard with statistics and recent activity
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private ReservationServiceInterface reservationService;

    @Override
    public void init() throws ServletException {
        reservationService = new ReservationServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get dashboard statistics
        Map<String, Object> stats = reservationService.getDashboardStats();

        // Get today's activity
        Map<String, Object> todayActivity = reservationService.getTodayActivity();

        // Get recent reservations (last 10)
        List<Reservation> recentReservations = reservationService.getAllReservations();
        if (recentReservations.size() > 10) {
            recentReservations = recentReservations.subList(0, 10);
        }

        // Get upcoming check-ins for today
        List<Reservation> upcomingCheckIns = reservationService.getReservationsByDateRange(
            new java.sql.Date(System.currentTimeMillis()),
            new java.sql.Date(System.currentTimeMillis() + 86400000) // tomorrow
        );

        // Set request attributes
        request.setAttribute("stats", stats);
        request.setAttribute("todayActivity", todayActivity);
        request.setAttribute("recentReservations", recentReservations);
        request.setAttribute("upcomingCheckIns", upcomingCheckIns);
        request.setAttribute("currentPage", "dashboard");

        // Forward to dashboard JSP
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/dashboard/home.jsp");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Redirect to GET
        doGet(request, response);
    }
}
