package com.oceanview.resort.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Date Utility Class
 * Provides date manipulation and formatting methods
 */
public class DateUtil {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String DISPLAY_DATE_FORMAT = "MMM dd, yyyy";
    private static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * Parse date string to Date object
     *
     * @param dateStr The date string in yyyy-MM-dd format
     * @return Date object
     * @throws ParseException if parsing fails
     */
    public static Date parseDate(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        sdf.setLenient(false);
        return sdf.parse(dateStr.trim());
    }

    /**
     * Format Date object to string (yyyy-MM-dd)
     *
     * @param date The date to format
     * @return Formatted date string
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        return sdf.format(date);
    }

    /**
     * Format Date for display (MMM dd, yyyy)
     *
     * @param date The date to format
     * @return Formatted date string
     */
    public static String formatDisplayDate(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DISPLAY_DATE_FORMAT);
        return sdf.format(date);
    }

    /**
     * Format Date with time (yyyy-MM-dd HH:mm:ss)
     *
     * @param date The date to format
     * @return Formatted date-time string
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_FORMAT);
        return sdf.format(date);
    }

    /**
     * Calculate number of nights between two dates
     *
     * @param checkIn Check-in date
     * @param checkOut Check-out date
     * @return Number of nights
     */
    public static int calculateNights(Date checkIn, Date checkOut) {
        if (checkIn == null || checkOut == null) {
            return 0;
        }
        long diffInMillis = checkOut.getTime() - checkIn.getTime();
        return (int) (diffInMillis / (1000 * 60 * 60 * 24));
    }

    /**
     * Add days to a date
     *
     * @param date The base date
     * @param days Number of days to add (can be negative)
     * @return New date with days added
     */
    public static Date addDays(Date date, int days) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return cal.getTime();
    }

    /**
     * Get today's date with time reset to 00:00:00
     *
     * @return Today's date
     */
    public static Date getToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Get tomorrow's date
     *
     * @return Tomorrow's date
     */
    public static Date getTomorrow() {
        return addDays(getToday(), 1);
    }

    /**
     * Get date after specified number of days from today
     *
     * @param days Number of days
     * @return Date after specified days
     */
    public static Date getDateAfter(int days) {
        return addDays(getToday(), days);
    }

    /**
     * Check if date is today
     *
     * @param date The date to check
     * @return true if date is today, false otherwise
     */
    public static boolean isToday(Date date) {
        if (date == null) {
            return false;
        }
        Date today = getToday();
        return formatDate(date).equals(formatDate(today));
    }

    /**
     * Check if date is in the past
     *
     * @param date The date to check
     * @return true if date is in the past, false otherwise
     */
    public static boolean isPast(Date date) {
        if (date == null) {
            return false;
        }
        return date.before(getToday());
    }

    /**
     * Check if date is in the future
     *
     * @param date The date to check
     * @return true if date is in the future, false otherwise
     */
    public static boolean isFuture(Date date) {
        if (date == null) {
            return false;
        }
        return date.after(getToday());
    }

    /**
     * Check if a date is within a range
     *
     * @param date The date to check
     * @param startDate Range start date
     * @param endDate Range end date
     * @return true if date is within range (inclusive), false otherwise
     */
    public static boolean isInRange(Date date, Date startDate, Date endDate) {
        if (date == null || startDate == null || endDate == null) {
            return false;
        }
        return !date.before(startDate) && !date.after(endDate);
    }

    /**
     * Check if two date ranges overlap
     *
     * @param start1 First range start
     * @param end1 First range end
     * @param start2 Second range start
     * @param end2 Second range end
     * @return true if ranges overlap, false otherwise
     */
    public static boolean rangesOverlap(Date start1, Date end1, Date start2, Date end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        return !end1.before(start2) && !start1.after(end2);
    }

    /**
     * Get the first day of current month
     *
     * @return First day of current month
     */
    public static Date getFirstDayOfMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Get the last day of current month
     *
     * @return Last day of current month
     */
    public static Date getLastDayOfMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * Get start of date (00:00:00)
     *
     * @param date The date
     * @return Start of the date
     */
    public static Date getStartOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Get end of date (23:59:59)
     *
     * @param date The date
     * @return End of the date
     */
    public static Date getEndOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * Get current timestamp
     *
     * @return Current Date and Time
     */
    public static Date now() {
        return new Date();
    }

    /**
     * Get age in days from a past date
     *
     * @param pastDate The past date
     * @return Number of days since past date
     */
    public static long getDaysSince(Date pastDate) {
        if (pastDate == null) {
            return 0;
        }
        long diffInMillis = now().getTime() - pastDate.getTime();
        return diffInMillis / (1000 * 60 * 60 * 24);
    }

    /**
     * Get days remaining until a future date
     *
     * @param futureDate The future date
     * @return Number of days until future date
     */
    public static long getDaysUntil(Date futureDate) {
        if (futureDate == null) {
            return 0;
        }
        long diffInMillis = futureDate.getTime() - now().getTime();
        return diffInMillis / (1000 * 60 * 60 * 24);
    }
}
