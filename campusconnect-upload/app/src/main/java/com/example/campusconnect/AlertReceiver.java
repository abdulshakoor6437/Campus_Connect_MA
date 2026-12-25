package com.example.campusconnect;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Receives in-app alert broadcasts and posts them to the notification area. */
public class AlertReceiver extends BroadcastReceiver {

    public static final String ACTION_ALERT = "com.example.campusconnect.ACTION_ALERT";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_MESSAGE = "message";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ACTION_ALERT.equals(intent.getAction())) {
            return;
        }
        NotificationHelper.show(context,
                intent.getStringExtra(EXTRA_TITLE),
                intent.getStringExtra(EXTRA_MESSAGE));
    }
}
