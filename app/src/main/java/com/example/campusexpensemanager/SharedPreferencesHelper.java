package com.example.campusexpensemanager;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

public class SharedPreferencesHelper {

    private static final String PREF_NAME = "user_prefs";

    private static final String KEY_EMAIL = "saved_email";
    private static final String KEY_BUDGET = "monthly_budget";
    private static final String KEY_LANGUAGE = "language";

    private final SharedPreferences prefs;

    public SharedPreferencesHelper(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ==========================================================
    // EMAIL
    // ==========================================================
    public void saveEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    // ==========================================================
    // BUDGET
    // ==========================================================
    public void saveBudget(int amount) {
        prefs.edit().putInt(KEY_BUDGET, amount).apply();
    }

    public int getBudget() {
        return prefs.getInt(KEY_BUDGET, 0);
    }

    // ==========================================================
    // LANGUAGE
    // ==========================================================
    public void saveLanguage(String lang) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public String getLanguage() {
        return prefs.getString(KEY_LANGUAGE, "vi");
    }

    // ==========================================================
    // AVATAR — Lưu theo email
    // ==========================================================
    public void saveAvatar(String email, byte[] bytes) {
        if (email == null || email.isEmpty() || bytes == null) return;

        String key = "avatar_user_" + email;
        prefs.edit()
                .putString(key, Base64.encodeToString(bytes, Base64.DEFAULT))
                .apply();
    }

    public byte[] getAvatar(String email) {
        if (email == null || email.isEmpty()) return null;

        String key = "avatar_user_" + email;
        String stored = prefs.getString(key, "");

        if (stored == null || stored.isEmpty()) return null;

        return Base64.decode(stored, Base64.DEFAULT);
    }

    // ==========================================================
    // STATIC — dùng cho BroadcastReceiver
    // ==========================================================
    public static String getSavedEmailStatic(Context context) {
        SharedPreferencesHelper prefs = new SharedPreferencesHelper(context);
        return prefs.getEmail();
    }
}
