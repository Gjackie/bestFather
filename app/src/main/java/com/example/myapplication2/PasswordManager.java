package com.example.myapplication2;

import android.content.Context;
import android.content.SharedPreferences;
import java.security.MessageDigest;

public class PasswordManager {
    private static final String PREFS_NAME = "password_prefs";
    private static final String KEY_PASSWORD_HASH = "password_hash";
    private static final String KEY_PASSWORD_SET = "password_set";

    private final SharedPreferences prefs;

    public PasswordManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isPasswordSet() {
        return prefs.getBoolean(KEY_PASSWORD_SET, false);
    }

    public boolean setPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        String hash = hashPassword(password);
        prefs.edit()
            .putString(KEY_PASSWORD_HASH, hash)
            .putBoolean(KEY_PASSWORD_SET, true)
            .apply();
        return true;
    }

    public boolean verifyPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        String inputHash = hashPassword(password);
        String storedHash = prefs.getString(KEY_PASSWORD_HASH, "");
        return inputHash.equals(storedHash);
    }

    public void resetPassword() {
        prefs.edit()
            .remove(KEY_PASSWORD_HASH)
            .putBoolean(KEY_PASSWORD_SET, false)
            .apply();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }
}
