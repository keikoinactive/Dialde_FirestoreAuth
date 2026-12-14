package com.example.hashlogohomepage;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class AdminManager {

    public static final String ADMIN_EMAIL = "ashleyshane.dialde@hcdc.edu.ph";
    public static final String ADMIN_PASSWORD = "juliejulie2005.";
    public static final String ADMIN_NAME = "Ashley Shane Dialde";

    private static final String PREF_NAME = "HashBoxAdminPrefs";
    private static AdminManager instance;
    private final SharedPreferences prefs;

    public static class UserProfile {
        public String uid;
        public String name;
        public String email;
        public String password;
        public boolean isOnline;
        public String role;
        public String regDate;

        public UserProfile(String uid, String name, String email, String password, boolean isOnline, String role, String regDate) {
            this.uid = uid;
            this.name = name;
            this.email = email;
            this.password = password;
            this.isOnline = isOnline;
            this.role = role;
            this.regDate = regDate;
        }
    }

    private final List<UserProfile> createdAccounts = new ArrayList<>();

    private AdminManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // Admin Profile
        createdAccounts.add(new UserProfile("ADMIN-01", ADMIN_NAME, ADMIN_EMAIL, ADMIN_PASSWORD, true, "System Administrator 👑", "Oct 09, 2026"));
    }

    public static synchronized AdminManager getInstance(Context context) {
        if (instance == null) {
            instance = new AdminManager(context);
        }
        return instance;
    }

    public boolean isAdmin(String email) {
        return ADMIN_EMAIL.equalsIgnoreCase(email);
    }

    public boolean isDuplicateUser(String name, String email) {
        for (UserProfile u : createdAccounts) {
            if (u.name.equalsIgnoreCase(name) || u.email.equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    public boolean isPasswordCorrect(String email, String password) {
        if (isAdmin(email)) {
            return ADMIN_PASSWORD.equals(password);
        }
        for (UserProfile u : createdAccounts) {
            if (u.email.equalsIgnoreCase(email)) {
                return u.password == null || u.password.equals(password);
            }
        }
        return true; // Default match for demo if user exists
    }

    public void registerUserAccount(String name, String email, String password) {
        boolean found = false;
        for (UserProfile u : createdAccounts) {
            if (u.email.equalsIgnoreCase(email)) {
                found = true;
                u.isOnline = true;
                u.password = password;
                break;
            }
        }
        if (!found) {
            String uid = "USER-" + (createdAccounts.size() + 100);
            String role = isAdmin(email) ? "System Administrator 👑" : "Registered User";
            createdAccounts.add(new UserProfile(uid, name, email, password, true, role, "Just Now"));
        }
    }

    public List<UserProfile> getCreatedAccounts() {
        return createdAccounts;
    }

    public void setSessionState(String email, String name, boolean isNewUser) {
        prefs.edit()
                .putString("currentEmail", email)
                .putString("currentName", name)
                .putBoolean("isNewUser", isNewUser)
                .apply();
    }

    public String getCurrentEmail() {
        return prefs.getString("currentEmail", ADMIN_EMAIL);
    }

    public String getCurrentName() {
        return prefs.getString("currentName", ADMIN_NAME);
    }

    public boolean isNewUserSession() {
        return prefs.getBoolean("isNewUser", false);
    }
}