package com.example.kozlovskiy;

import android.content.SharedPreferences;

public class Transform {
    public static final String APP_PREFERENCES = "pr19_preferences";
    public static final String LOGIN = "login";
    public static final String PASSWORD = "password";

    public static int parseIntOrDefault(String whatParse, int defaultValue) {
        try {
            return Integer.parseInt(whatParse);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void SaveUser(SharedPreferences preferences, String login, String password) {
        preferences.edit().putString(LOGIN, login).putString(PASSWORD, password).apply();
    }
}