package com.oceanview.resort.util;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class ValidationUtilTest {

    @Test
    public void isValidName_returnsTrue_forValidName() {
        assertTrue(ValidationUtil.isValidName("John Perera"));
    }

    @Test
    public void isValidName_returnsFalse_forShortName() {
        assertFalse(ValidationUtil.isValidName("Jo"));
    }

    @Test
    public void isValidPhone_returnsTrue_forSriLankaFormat() {
        assertTrue(ValidationUtil.isValidPhone("0771234567"));
        assertTrue(ValidationUtil.isValidPhone("+94771234567"));
    }

    @Test
    public void isValidPhone_returnsFalse_forInvalidPhone() {
        assertFalse(ValidationUtil.isValidPhone("ABC123"));
    }

    @Test
    public void isValidDateRange_returnsTrue_forFutureValidRange() {
        Date checkIn = DateUtil.addDays(DateUtil.getToday(), 1);
        Date checkOut = DateUtil.addDays(DateUtil.getToday(), 3);

        assertTrue(ValidationUtil.isValidDateRange(checkIn, checkOut));
    }

    @Test
    public void isValidDateRange_returnsFalse_whenCheckoutBeforeCheckin() {
        Date checkIn = DateUtil.addDays(DateUtil.getToday(), 3);
        Date checkOut = DateUtil.addDays(DateUtil.getToday(), 1);

        assertFalse(ValidationUtil.isValidDateRange(checkIn, checkOut));
    }

    @Test
    public void isValidDateRange_returnsFalse_forPastCheckin() {
        Date checkIn = DateUtil.addDays(DateUtil.getToday(), -1);
        Date checkOut = DateUtil.addDays(DateUtil.getToday(), 1);

        assertFalse(ValidationUtil.isValidDateRange(checkIn, checkOut));
    }

    @Test
    public void isValidNumGuests_enforcesBounds() {
        assertFalse(ValidationUtil.isValidNumGuests(0));
        assertTrue(ValidationUtil.isValidNumGuests(4));
        assertFalse(ValidationUtil.isValidNumGuests(11));
    }

    @Test
    public void isValidNumNights_enforcesBoundaryValues() {
        assertTrue(ValidationUtil.isValidNumNights(1));
        assertTrue(ValidationUtil.isValidNumNights(30));
        assertFalse(ValidationUtil.isValidNumNights(0));
        assertFalse(ValidationUtil.isValidNumNights(31));
    }
}
