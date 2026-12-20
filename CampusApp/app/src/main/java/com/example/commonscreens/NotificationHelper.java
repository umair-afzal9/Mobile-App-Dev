package com.example.commonscreens;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

// One reusable function for in-app alerts: NotificationHelper.show(context, title, text)
public class NotificationHelper {
    private static final String CHANNEL_ID = "campus_channel";

    @SuppressLint("MissingPermission")
    public static void show(Context c, String title, String text) {
        // Android 13+ needs the user to allow notifications
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        // Android 8+ needs a notification channel
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Campus alerts", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
        // Tapping the notification opens the app from the start (safe login check)
        PendingIntent pi = PendingIntent.getActivity(c, 0,
                new Intent(c, SplashActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .setContentIntent(pi);

        NotificationManagerCompat.from(c).notify((int) System.currentTimeMillis(), b.build());
    }
}
