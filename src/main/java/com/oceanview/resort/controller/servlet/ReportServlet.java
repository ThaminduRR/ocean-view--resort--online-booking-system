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
import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Report Servlet
 * Handles report generation and display
 *
 * SERVLET: Implements Controller pattern for reports
 * Provides decision-making reports for management
 */
@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private ReservationServiceInterface reservationService;

    @Override
    public void init() throws ServletException {
        reservationService = new ReservationServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reportType = request.getParameter("type");

        if (reportType == null) {
            reportType = "dashboard";
        }

        switch (reportType) {
            case "occupancy":
                showOccupancyReport(request, response);
                break;

            case "revenue":
                showRevenueReport(request, response);
                break;

            case "all":
                showAllReservationsReport(request, response);
                break;

            case "dashboard":
            default:
                showReportsDashboard(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("filter".equals(action)) {
            String reportType = request.getParameter("reportType");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");

            if ("occupancy".equals(reportType)) {
                generateOccupancyReport(request, response, startDateStr, endDateStr);
            } else if ("revenue".equals(reportType)) {
                generateRevenueReport(request, response, startDateStr, endDateStr);
            } else {
                showReportsDashboard(request, response);
            }
        } else {
            doGet(request, response);
        }
    }

    /**
     * Show reports dashboard with all available reports
     */
    private void showReportsDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get statistics
        Map<String, Object> stats = reservationService.getDashboardStats();

        // Get today's reservations
        Date today = new Date(System.currentTimeMillis());
        List<Reservation> todayReservations = reservationService.getReservationsByDateRange(today, today);

        request.setAttribute("stats", stats);
        request.setAttribute("todayReservations", todayReservations);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reports/dashboard.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Show occupancy report
     */
    private void showOccupancyReport(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Reservation> allReservations = reservationService.getAllReservations();
        request.setAttribute("reservations", allReservations);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reports/occupancy.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Show revenue report
     */
    private void showRevenueReport(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Reservation> allReservations = reservationService.getAllReservations();
        request.setAttribute("reservations", allReservations);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reports/revenue.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Show all reservations report
     */
    private void showAllReservationsReport(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Reservation> allReservations = reservationService.getAllReservations();
        request.setAttribute("reservations", allReservations);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reports/all-reservations.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Generate occupancy report for date range
     */
    private void generateOccupancyReport(HttpServletRequest request, HttpServletResponse response,
                                          String startDateStr, String endDateStr)
            throws ServletException, IOException {

        try {
            Date startDate = Date.valueOf(startDateStr);
            Date endDate = Date.valueOf(endDateStr);

            List<Reservation> reservations = reservationService.getReservationsByDateRange(startDate, endDate);
            request.setAttribute("reservations", reservations);
            request.setAttribute("startDate", startDateStr);
            request.setAttribute("endDate", endDateStr);
            request.setAttribute("reportTitle", "Occupancy Report (" + startDateStr + " to " + endDateStr + ")");

        } catch (Exception e) {
            request.setAttribute("error", "Invalid date format");
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reports/occupancy.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Generate revenue report for date range
     */
    private void generateRevenueReport(HttpServletRequest request, HttpServletResponse response,
                                       String startDateStr, String endDateStr)
            throws ServletException, IOException {

        try {
            Date startDate = Date.valueOf(startDateStr);
            Date endDate = Date.valueOf(endDateStr);

            List<Reservation> reservations = reservationService.getReservationsByDateRange(startDate, endDate);
            request.setAttribute("reservations", reservations);
            request.setAttribute("startDate", startDateStr);
            request.setAttribute("endDate", endDateStr);
            request.setAttribute("reportTitle", "Revenue Report (" + startDateStr + " to " + endDateStr + ")");

        } catch (Exception e) {
            request.setAttribute("error", "Invalid date format");
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/jsp/reports/revenue.jsp");
        dispatcher.forward(request, response);
    }
}
