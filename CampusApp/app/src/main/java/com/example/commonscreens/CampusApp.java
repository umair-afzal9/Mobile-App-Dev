package com.example.commonscreens;

import android.app.Application;

// Runs on every app start: loads saved user data from SharedPreferences
public class CampusApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        UserStore.load(this);
    }
}
