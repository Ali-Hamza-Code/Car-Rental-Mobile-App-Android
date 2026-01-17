package com.example.carrentalcompany.helpers;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages user session using SharedPreferences
 */
public class SessionManager {
    private static final String PREF_NAME = "CarRentalSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_FULL_NAME = "fullName";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ROLE = "role";
    private static final String KEY_WALLET_BALANCE = "walletBalance";
    private static final String KEY_PROFILE_IMAGE = "profileImage";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Create login session
     */
    public void createSession(int userId, String email, String fullName, String phone,
            String role, double walletBalance, String profileImage) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_ROLE, role);
        editor.putFloat(KEY_WALLET_BALANCE, (float) walletBalance);
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.apply();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get user ID
     */
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get user email
     */
    public String getEmail() {
        return pref.getString(KEY_EMAIL, "");
    }

    /**
     * Get user full name
     */
    public String getFullName() {
        return pref.getString(KEY_FULL_NAME, "");
    }

    /**
     * Get user phone
     */
    public String getPhone() {
        return pref.getString(KEY_PHONE, "");
    }

    /**
     * Get user role
     */
    public String getRole() {
        return pref.getString(KEY_ROLE, "customer");
    }

    /**
     * Get wallet balance
     */
    public double getWalletBalance() {
        return pref.getFloat(KEY_WALLET_BALANCE, 0f);
    }

    /**
     * Update wallet balance
     */
    public void updateWalletBalance(double balance) {
        editor.putFloat(KEY_WALLET_BALANCE, (float) balance);
        editor.apply();
    }

    /**
     * Get profile image URL
     */
    public String getProfileImage() {
        return pref.getString(KEY_PROFILE_IMAGE, "");
    }

    /**
     * Update profile info
     */
    public void updateProfile(String fullName, String phone, String profileImage) {
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_PHONE, phone);
        if (profileImage != null) {
            editor.putString(KEY_PROFILE_IMAGE, profileImage);
        }
        editor.apply();
    }

    /**
     * Check if user is customer
     */
    public boolean isCustomer() {
        return "customer".equals(getRole());
    }

    /**
     * Check if user is employee
     */
    public boolean isEmployee() {
        return "employee".equals(getRole());
    }

    /**
     * Check if user is manager
     */
    public boolean isManager() {
        return "manager".equals(getRole());
    }

    /**
     * Clear session data (logout)
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
