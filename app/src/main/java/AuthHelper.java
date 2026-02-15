package com.hisabkitab.auth;

import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Handles password hashing for secure storage. Uses SHA-256 with salt.
 * For production, consider using AndroidX Security Crypto or Argon2.
 */
public final class AuthHelper {

    private static final String TAG = "AuthHelper";
    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;

    private AuthHelper() {}

    /**
     * Hash password with a random salt. Returns "salt:hash" encoded in Base64.
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) return "";
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        byte[] hash = hashWithSalt(password, salt);
        String saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP);
        String hashB64 = Base64.encodeToString(hash, Base64.NO_WRAP);
        return saltB64 + ":" + hashB64;
    }

    /**
     * Verify password against stored "salt:hash" value.
     */
    public static boolean verifyPassword(String password, String storedSaltAndHash) {
        if (password == null || storedSaltAndHash == null || !storedSaltAndHash.contains(":"))
            return false;
        String[] parts = storedSaltAndHash.split(":", 2);
        byte[] salt = Base64.decode(parts[0], Base64.NO_WRAP);
        byte[] expectedHash = Base64.decode(parts[1], Base64.NO_WRAP);
        byte[] actualHash = hashWithSalt(password, salt);
        if (expectedHash.length != actualHash.length) return false;
        int diff = 0;
        for (int i = 0; i < expectedHash.length; i++) diff |= expectedHash[i] ^ actualHash[i];
        return diff == 0;
    }

    private static byte[] hashWithSalt(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            md.update(password.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "SHA-256 not available", e);
            throw new RuntimeException(e);
        }
    }
}
