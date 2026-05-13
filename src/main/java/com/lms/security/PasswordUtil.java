package com.lms.security;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * PasswordUtil — salted SHA-256 password hashing.
 *
 * Every password is stored as:
 *   hash  = SHA-256( salt + plaintext )   (hex string)
 *   salt  = 32 random bytes encoded as Base64
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class PasswordUtil {

    private static final Logger LOG = Logger.getLogger(PasswordUtil.class.getName());
    private static final String ALGORITHM = "SHA-256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {} // utility class — no instances

    // ── salt generation ───────────────────────────────────────
    /**
     * Generate a cryptographically random 32-byte salt, Base64-encoded.
     */
    public static String generateSalt() {
        byte[] salt = new byte[32];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    // ── hashing ───────────────────────────────────────────────
    /**
     * Hash a plaintext password with the given salt.
     *
     * @param plaintext the raw password
     * @param salt      the Base64-encoded salt
     * @return lowercase hex SHA-256 digest of (salt + plaintext)
     */
    public static String hash(String plaintext, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            String saltedInput = salt + plaintext;
            byte[] digest = md.digest(saltedInput.getBytes("UTF-8"));
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        } catch (java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("UTF-8 encoding not available", e);
        }
    }

    /**
     * Verify a plaintext password against a stored hash and salt.
     *
     * @param plaintext    password entered by the user
     * @param storedHash   hash stored in the database
     * @param storedSalt   salt stored in the database
     * @return true if the password matches
     */
    public static boolean verify(String plaintext, String storedHash, String storedSalt) {
        String computed = hash(plaintext, storedSalt);
        return computed.equalsIgnoreCase(storedHash);
    }

    // ── strength check ────────────────────────────────────────
    /**
     * Returns true if the password meets the minimum strength policy:
     *  - At least 8 characters
     *  - At least one uppercase letter
     *  - At least one digit
     *  - At least one special character
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasUpper   = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit   = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
        return hasUpper && hasDigit && hasSpecial;
    }

    /** Returns a human-readable strength description. */
    public static String strengthLabel(String password) {
        if (password == null || password.length() < 6) return "Weak";
        int score = 0;
        if (password.length() >= 8)                                         score++;
        if (password.chars().anyMatch(Character::isUpperCase))              score++;
        if (password.chars().anyMatch(Character::isDigit))                  score++;
        if (password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) score++;
        return switch (score) {
            case 4    -> "Strong";
            case 3    -> "Good";
            case 2    -> "Fair";
            default   -> "Weak";
        };
    }

    // ── helpers ───────────────────────────────────────────────
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
