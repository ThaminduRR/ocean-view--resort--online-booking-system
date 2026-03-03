package com.oceanview.resort.factory;

import com.oceanview.resort.dao.impl.ReservationDAOImpl;
import com.oceanview.resort.dao.impl.RoomTypeDAOImpl;
import com.oceanview.resort.dao.impl.UserDAOImpl;
import com.oceanview.resort.dao.interfaces.ReservationDAOInterface;
import com.oceanview.resort.dao.interfaces.RoomTypeDAOInterface;
import com.oceanview.resort.dao.interfaces.UserDAOInterface;

/**
 * DAO Factory Class
 * Implements Factory Pattern for creating DAO instances
 *
 * DESIGN PATTERN: Factory
 * Centralizes DAO object creation and promotes loose coupling
 */
public class DAOFactory {

    // Singleton instance
    private static DAOFactory instance;

    // DAO instances (lazy initialization)
    private UserDAOInterface userDAO;
    private ReservationDAOInterface reservationDAO;
    private RoomTypeDAOInterface roomTypeDAO;

    /**
     * Private constructor for Singleton
     */
    private DAOFactory() {
    }

    /**
     * Get singleton instance of DAOFactory
     *
     * @return DAOFactory instance
     */
    public static synchronized DAOFactory getInstance() {
        if (instance == null) {
            instance = new DAOFactory();
        }
        return instance;
    }

    /**
     * Get User DAO instance
     *
     * @return UserDAOInterface instance
     */
    public UserDAOInterface getUserDAO() {
        if (userDAO == null) {
            userDAO = new UserDAOImpl();
        }
        return userDAO;
    }

    /**
     * Get Reservation DAO instance
     *
     * @return ReservationDAOInterface instance
     */
    public ReservationDAOInterface getReservationDAO() {
        if (reservationDAO == null) {
            reservationDAO = new ReservationDAOImpl();
        }
        return reservationDAO;
    }

    /**
     * Get RoomType DAO instance
     *
     * @return RoomTypeDAOInterface instance
     */
    public RoomTypeDAOInterface getRoomTypeDAO() {
        if (roomTypeDAO == null) {
            roomTypeDAO = new RoomTypeDAOImpl();
        }
        return roomTypeDAO;
    }

    /**
     * Reset all DAO instances (useful for testing)
     */
    public void reset() {
        userDAO = null;
        reservationDAO = null;
        roomTypeDAO = null;
    }
}
