package com.example.commonscreens;

import android.content.Context;
import android.content.SharedPreferences;

// Local account data. Defaults are hardcoded, changes are saved in SharedPreferences.
public class UserStore {
    public static String name = "Muhammad";
    public static String email = "student@test.com";
    public static String password = "123456";

    private static final String FILE = "campus_user";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static void load(Context c) {
        SharedPreferences p = prefs(c);
        name = p.getString("name", name);
        email = p.getString("email", email);
        password = p.getString("password", password);
    }

    public static void save(Context c) {
        prefs(c).edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password", password)
                .apply();
    }

    public static boolean isLoggedIn(Context c) {
        return prefs(c).getBoolean("logged_in", false);
    }

    public static void setLoggedIn(Context c, boolean value) {
        prefs(c).edit().putBoolean("logged_in", value).apply();
    }
}
