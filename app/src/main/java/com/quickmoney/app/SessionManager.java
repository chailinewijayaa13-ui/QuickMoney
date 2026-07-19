package com.quickmoney.app;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "QuickMoneySession";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_BRANCH = "selected_branch";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void setRole(String role) {
        editor.putString(KEY_ROLE, role);
        editor.apply();
    }

    public String getRole() {
        return pref.getString(KEY_ROLE, "ADMIN");
    }

    public void setBranch(String branch) {
        editor.putString(KEY_BRANCH, branch);
        editor.apply();
    }

    public String getBranch() {
        return pref.getString(KEY_BRANCH, "");
    }

    public void saveProfile(String name, String email) {
        editor.putString(KEY_NAME + "_" + getRole(), name);
        editor.putString(KEY_EMAIL + "_" + getRole(), email);
        editor.apply();
    }

    public String getName() {
        String defaultName = getRole().equals("ADMIN") ? "QuickMoney Admin" : "QuickMoney Owner";
        return pref.getString(KEY_NAME + "_" + getRole(), defaultName);
    }

    public String getEmail() {
        String defaultEmail = getRole().equals("ADMIN") ? "admin@quickmoney.com" : "owner@quickmoney.com";
        return pref.getString(KEY_EMAIL + "_" + getRole(), defaultEmail);
    }

    public void logout() {
        // We keep profile info but clear branch/session if needed
        editor.remove(KEY_BRANCH);
        editor.apply();
    }
}