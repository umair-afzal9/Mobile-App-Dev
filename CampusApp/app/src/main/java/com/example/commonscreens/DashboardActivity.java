package com.example.commonscreens;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class DashboardActivity extends AppCompatActivity {

    // Asks the user to allow notifications (Android 13+)
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Name and email come from the Intent, or from saved data if the app was reopened
        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        if (name == null) name = UserStore.name;
        if (email == null) email = UserStore.email;
        final String userName = name;
        final String userEmail = email;

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        open(R.id.cardCourses, CoursesActivity.class);
        open(R.id.cardNews, NewsActivity.class);
        open(R.id.cardBrowser, BrowserActivity.class);
        open(R.id.cardMap, MapActivity.class);
        open(R.id.cardScan, ScanActivity.class);

        findViewById(R.id.cardSync).setOnClickListener(v ->
                SyncManager.run(this, new DbHelper(this), null));

        findViewById(R.id.cardNotifications).setOnClickListener(v -> {
            NotificationHelper.show(this,
                    getString(R.string.alert_title), getString(R.string.alert_test));
            Toast.makeText(this, R.string.alert_sent, Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.cardProfile).setOnClickListener(v -> {
            Intent i = new Intent(this, ProfileActivity.class);
            i.putExtra("name", userName);
            i.putExtra("email", userEmail);
            startActivity(i);
        });
    }

    private void open(int cardId, Class<?> target) {
        findViewById(cardId).setOnClickListener(v -> startActivity(new Intent(this, target)));
    }
}
