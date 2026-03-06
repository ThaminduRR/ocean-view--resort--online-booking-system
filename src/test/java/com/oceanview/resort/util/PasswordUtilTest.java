package com.oceanview.resort.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordUtilTest {

    @Test
    public void hashAndVerifyPassword_success() {
        String plain = "Pass123";
        String hash = PasswordUtil.hashPassword(plain);

        assertNotNull(hash);
        assertTrue(PasswordUtil.verifyPassword(plain, hash));
        assertFalse(PasswordUtil.verifyPassword("Wrong123", hash));
    }

    @Test(expected = IllegalArgumentException.class)
    public void hashPassword_throws_forEmptyPassword() {
        PasswordUtil.hashPassword("");
    }

    @Test
    public void isPasswordStrong_checksMinimumPolicy() {
        assertTrue(PasswordUtil.isPasswordStrong("Strong1"));
        assertFalse(PasswordUtil.isPasswordStrong("short"));
        assertFalse(PasswordUtil.isPasswordStrong("onlyletters"));
        assertFalse(PasswordUtil.isPasswordStrong("1234567"));
    }
}
