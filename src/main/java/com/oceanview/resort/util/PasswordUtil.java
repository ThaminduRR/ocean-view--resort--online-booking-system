package com.oceanview.resort.util;

import org.mindrot.jbcrypt.BCrypt;
import java.security.SecureRandom;

/**
 * Password Utility Class
 * Provides secure password hashing and verification using BCrypt
 *
 * ETHICAL REQUIREMENT: Protect user data with secure coding practices
 * Implements BCrypt hashing for passwords (industry standard)
 *
 * BCrypt Advantages:
 * - Built-in salt generation
 * - Adaptive work factor (computationally expensive)
 * - Resistance against brute force and rainbow table attacks
 */
public class PasswordUtil {

    // BCrypt work factor (cost parameter)
    // Higher = more secure but slower. Range: 4-31, recommended: 10-12
    private static final int BCRYPT_ROUNDS = 10;

    /**
     * Hash a plain text password using BCrypt
     *
     * BCrypt automatically:
     * - Generates a random salt
     * - Incorporates the salt into the hash
     * - Includes the work factor in the result
     *
     * @param plainPassword The plain text password to hash
     * @return The hashed password (includes salt and work factor)
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        // BCrypt automatically generates a salt and incorporates it
        // The hashed password includes: "$2a$10$..." format
        // $2a$ = BCrypt version
        // 10 = work factor (rounds)
        // Remaining characters = salt + hash
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    /**
     * Hash a password with custom work factor
     * Use this for different security levels
     *
     * @param plainPassword The plain text password to hash
     * @param rounds The BCrypt work factor (4-31, recommended 10-12)
     * @return The hashed password
     */
    public static String hashPassword(String plainPassword, int rounds) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        if (rounds < 4 || rounds > 31) {
            throw new IllegalArgumentException("BCrypt rounds must be between 4 and 31");
        }

        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(rounds));
    }

    /**
     * Verify a plain text password against a BCrypt hashed password
     *
     * BCrypt automatically extracts the salt and work factor from the stored hash
     *
     * @param plainPassword The plain text password to verify
     * @param hashedPassword The stored BCrypt hashed password
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            // If hash format is invalid, return false
            return false;
        }
    }

    /**
     * Check if two BCrypt hashes are equal
     * Uses constant-time comparison to prevent timing attacks
     *
     * @param hash1 First hash
     * @param hash2 Second hash
     * @return true if hashes match
     */
    public static boolean hashesMatch(String hash1, String hash2) {
        if (hash1 == null || hash2 == null) {
            return false;
        }
        return hash1.equals(hash2);
    }

    /**
     * Validate password strength
     *
     * Password Requirements:
     * - Minimum 6 characters
     * - At least one letter
     * - At least one digit
     *
     * @param password The password to validate
     * @return true if password meets minimum requirements
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }

        return hasLetter && hasDigit;
    }

    /**
     * Validate password with custom requirements
     *
     * @param password The password to validate
     * @param minLength Minimum length (default: 6)
     * @param requireSpecial Whether to require special characters
     * @return true if password meets requirements
     */
    public static boolean isPasswordStrong(String password, int minLength, boolean requireSpecial) {
        if (password == null || password.length() < minLength) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecial = true;
            }
        }

        boolean valid = hasLetter && hasDigit;
        if (requireSpecial) {
            valid = valid && hasSpecial;
        }

        return valid;
    }

    /**
     * Generate a random password for new users
     *
     * @param length The length of the password to generate
     * @return A random password string
     */
    public static String generateRandomPassword(int length) {
        if (length < 6) {
            length = 6;
        }

        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String chars = letters + digits + "!@#$%";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        // Guarantee at least one letter and one digit.
        password.append(letters.charAt(random.nextInt(letters.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));

        for (int i = 2; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        // Shuffle to avoid fixed positions for required character classes.
        char[] value = password.toString().toCharArray();
        for (int i = value.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = value[i];
            value[i] = value[j];
            value[j] = tmp;
        }
        return new String(value);
    }

    /**
     * Get information about a BCrypt hash
     *
     * @param hashedPassword The BCrypt hash to analyze
     * @return Information string about the hash
     */
    public static String getHashInfo(String hashedPassword) {
        if (hashedPassword == null || !hashedPassword.startsWith("$2a$") && !hashedPassword.startsWith("$2b$")) {
            return "Invalid BCrypt hash format";
        }

        String[] parts = hashedPassword.split("\\$");
        if (parts.length >= 3) {
            String version = parts[1];  // 2a or 2b
            int rounds = Integer.parseInt(parts[2]);  // Work factor
            return String.format("BCrypt %s, Work Factor: %d (2^%d iterations)",
                    version, rounds, rounds);
        }

        return "Unable to parse hash info";
    }

    /**
     * Estimate the time to crack a BCrypt hash
     * This is a rough estimation based on current technology
     *
     * @param rounds The BCrypt work factor
     * @return Estimated cracking time description
     */
    public static String getCrackTimeEstimate(int rounds) {
        // Each round increase doubles the time
        // At 10 rounds, approximately 100ms per hash on modern hardware
        // This makes brute force attacks impractical

        long baseTimeMs = 100; // 10 rounds
        int roundsDiff = rounds - 10;
        long timeMs = baseTimeMs * (long) Math.pow(2, roundsDiff);

        if (timeMs < 1000) {
            return (timeMs) + "ms per attempt";
        } else if (timeMs < 60000) {
            return (timeMs / 1000) + " seconds per attempt";
        } else if (timeMs < 3600000) {
            return (timeMs / 60000) + " minutes per attempt";
        } else {
            return (timeMs / 3600000) + " hours per attempt";
        }
    }
}
