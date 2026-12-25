package com.example.campusconnect;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

/** Reusable device alerts: any module calls {@link #broadcast}. */
public final class NotificationHelper {

    private static final String CHANNEL_ID = "campus_alerts";

    private NotificationHelper() {
    }

    /** Sends an in-app broadcast that {@link AlertReceiver} turns into a notification. */
    public static void broadcast(Context context, String title, String message) {
        Intent intent = new Intent(context, AlertReceiver.class);
        intent.setAction(AlertReceiver.ACTION_ALERT);
        intent.putExtra(AlertReceiver.EXTRA_TITLE, title);
        intent.putExtra(AlertReceiver.EXTRA_MESSAGE, message);
        context.sendBroadcast(intent);
    }

    static void show(Context context, String title, String message) {
        boolean enabled = context
                .getSharedPreferences(CampusConnectApp.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(CampusConnectApp.KEY_NOTIFICATIONS, true);
        if (!enabled) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.alert_channel_name),
                    NotificationManager.IMPORTANCE_HIGH));
        }
        // SplashActivity is the launcher, so tapping never skips the login screen.
        Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        PendingIntent pending = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pending)
                .setAutoCancel(true);
        manager.notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE), builder.build());
    }
}
