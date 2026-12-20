package com.example.commonscreens;

import android.content.Context;
import android.content.SharedPreferences;

// Small app settings stored in SharedPreferences
public class AppPrefs {
    private static final String FILE = "campus_settings";
    public static final String DEFAULT_URL = "https://www.wikipedia.org";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static long getLastSync(Context c) {
        return prefs(c).getLong("last_sync", 0);
    }

    public static void setLastSync(Context c, long time) {
        prefs(c).edit().putLong("last_sync", time).apply();
    }

    public static String getLastUrl(Context c) {
        return prefs(c).getString("last_url", DEFAULT_URL);
    }

    public static void setLastUrl(Context c, String url) {
        prefs(c).edit().putString("last_url", url).apply();
    }
}
