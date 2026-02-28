package com.pharmaledger.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for password hashing using SHA-256.
 *
 * ⚠️ MIGRATION NOTE: After enabling this, all existing plain-text passwords
 * in the Users table must be re-hashed once. Run the following SQL to update
 * the default admin password (or reset each user):
 * UPDATE Users SET password = '<sha256_of_new_password>' WHERE username =
 * 'admin';
 */
public class PasswordUtils {

    private PasswordUtils() {
    }

    /**
     * Hashes a raw password using SHA-256.
     *
     * @param rawPassword the plain-text password
     * @return lowercase hex-encoded SHA-256 hash
     */
    public static String hash(String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies whether a raw password matches a stored SHA-256 hash.
     *
     * @param rawPassword the plain-text password submitted by the user
     * @param storedHash  the SHA-256 hash stored in the database
     * @return true if they match
     */
    public static boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null)
            return false;
        return hash(rawPassword).equals(storedHash);
    }
}
