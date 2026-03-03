package com.oceanview.resort.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * Validation Utility Class
 * Provides input validation methods to prevent invalid data entry
 *
 * VALIDATION REQUIREMENT: Implement proper validation mechanisms
 * to restrict invalid entries to the system
 */
public class ValidationUtil {

    // Email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Sri Lanka phone number patterns
    // Format: +94XXXXXXXXX or 0XXXXXXXXX
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^(\\+94|0)?[0-9]{9,10}$"
    );

    // Name pattern (letters, spaces, hyphens, apostrophes)
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[A-Za-z\\s\\-']{3,100}$"
    );

    // Reservation ID pattern (OVR + 8 digits)
    private static final Pattern RESERVATION_ID_PATTERN = Pattern.compile(
        "^OVR[0-9]{8}$"
    );

    /**
     * Validate email address
     *
     * @param email The email address to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate Sri Lanka phone number
     * Accepts formats: +94XXXXXXXXX, 0XXXXXXXXX, XXXXXXXXX
     *
     * @param phone The phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validate person name (guest name, staff name, etc.)
     * Must be 3-100 characters, letters only with spaces, hyphens, apostrophes
     *
     * @param name The name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validate reservation ID format
     * Format: OVR followed by 8 digits (e.g., OVR2024121901)
     *
     * @param reservationId The reservation ID to validate
     * @return true if valid format, false otherwise
     */
    public static boolean isValidReservationId(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            return false;
        }
        return RESERVATION_ID_PATTERN.matcher(reservationId.trim()).matches();
    }

    /**
     * Validate date range for reservations
     * Check-out must be after check-in
     * Check-in must be today or in the future
     *
     * @param checkIn The check-in date
     * @param checkOut The check-out date
     * @return true if valid range, false otherwise
     */
    public static boolean isValidDateRange(Date checkIn, Date checkOut) {
        if (checkIn == null || checkOut == null) {
            return false;
        }

        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);
        Date today = todayCal.getTime();

        // Check-out must be after check-in
        if (!checkOut.after(checkIn)) {
            return false;
        }

        // Check-in must be today or in the future
        Calendar checkInCal = Calendar.getInstance();
        checkInCal.setTime(checkIn);
        checkInCal.set(Calendar.HOUR_OF_DAY, 0);
        checkInCal.set(Calendar.MINUTE, 0);
        checkInCal.set(Calendar.SECOND, 0);
        checkInCal.set(Calendar.MILLISECOND, 0);
        if (checkInCal.getTime().before(today)) {
            return false;
        }

        return true;
    }

    /**
     * Validate date string format (YYYY-MM-DD)
     *
     * @param dateStr The date string to validate
     * @return true if valid format, false otherwise
     */
    public static boolean isValidDateFormat(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return false;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);

        try {
            sdf.parse(dateStr.trim());
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * Validate number of guests
     * Must be between 1 and 10
     *
     * @param numGuests The number of guests
     * @return true if valid, false otherwise
     */
    public static boolean isValidNumGuests(int numGuests) {
        return numGuests >= 1 && numGuests <= 10;
    }

    /**
     * Validate number of nights
     * Must be between 1 and 30
     *
     * @param numNights The number of nights
     * @return true if valid, false otherwise
     */
    public static boolean isValidNumNights(int numNights) {
        return numNights >= 1 && numNights <= 30;
    }

    /**
     * Validate username
     * Must be 3-20 characters, alphanumeric with underscores
     *
     * @param username The username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        return username.matches("^[A-Za-z0-9_]{3,20}$");
    }

    /**
     * Validate address
     * Must be 10-500 characters
     *
     * @param address The address to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return false;
        }
        int length = address.trim().length();
        return length >= 10 && length <= 500;
    }

    /**
     * Validate monetary amount (positive number)
     *
     * @param amount The amount to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAmount(double amount) {
        return amount > 0 && amount <= 1000000;
    }

    /**
     * Sanitize string input to prevent XSS attacks
     *
     * @param input The input string to sanitize
     * @return Sanitized string
     */
    public static String sanitize(String input) {
        if (input == null) {
            return null;
        }
        return input.trim()
                   .replaceAll("<", "&lt;")
                   .replaceAll(">", "&gt;")
                   .replaceAll("\"", "&quot;")
                   .replaceAll("'", "&#x27;");
    }

    /**
     * Validate reservation status
     *
     * @param status The status to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidStatus(String status) {
        if (status == null) {
            return false;
        }
        return status.matches("^(PENDING|CONFIRMED|CHECKED_IN|CHECKED_OUT|CANCELLED)$");
    }

    /**
     * Get validation error message for a field
     *
     * @param field The field name
     * @param value The value that failed validation
     * @return Error message
     */
    public static String getErrorMessage(String field, String value) {
        switch (field.toLowerCase()) {
            case "email":
                return "Invalid email format. Please enter a valid email address.";
            case "phone":
            case "contact":
                return "Invalid phone number. Please enter a valid Sri Lankan phone number.";
            case "name":
            case "guest_name":
                return "Invalid name. Name must be 3-100 characters (letters only).";
            case "reservation_id":
                return "Invalid reservation ID format.";
            case "username":
                return "Invalid username. Must be 3-20 characters (alphanumeric with underscores).";
            case "address":
                return "Invalid address. Must be 10-500 characters.";
            case "password":
                return "Invalid password. Must be at least 6 characters with letters and numbers.";
            case "date_range":
                return "Invalid date range. Check-out must be after check-in, and check-in cannot be in the past.";
            case "num_guests":
                return "Invalid number of guests. Must be between 1 and 10.";
            case "num_nights":
                return "Invalid number of nights. Must be between 1 and 30.";
            default:
                return "Invalid value for " + field + ".";
        }
    }
}
