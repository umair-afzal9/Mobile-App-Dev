package com.example.commonscreens;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private boolean opened = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        findViewById(R.id.splashRoot).setOnClickListener(v -> next());
        new Handler(Looper.getMainLooper()).postDelayed(this::next, 2000);
    }

    private void next() {
        if (opened || isFinishing()) return;
        opened = true;
        // Already logged in? Go straight to the Dashboard
        Class<?> target = UserStore.isLoggedIn(this) ? DashboardActivity.class : LoginActivity.class;
        startActivity(new Intent(this, target));
        finish();
    }
}
