package com.example.finalproject;

import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ForegroundAppService extends Service {

    private static final String TAG = "ForegroundAppService";
    private Handler handler;
    private Runnable runnable;

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler();
        runnable = this::captureForegroundApp;
        handler.postDelayed(runnable, 3000);
    }

    private void captureForegroundApp() {
        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        if (usm == null) {
            Log.e(TAG, "UsageStatsManager not available");
            return;
        }

        long endTime = System.currentTimeMillis();
        long beginTime = endTime - 5000;

        UsageEvents usageEvents = usm.queryEvents(beginTime, endTime);
        UsageEvents.Event lastEvent = null;

        while (usageEvents.hasNextEvent()) {
            UsageEvents.Event event = new UsageEvents.Event();
            usageEvents.getNextEvent(event);
            if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                lastEvent = event;
            }
        }

        if (lastEvent != null) {
            String packageName = lastEvent.getPackageName();
            String timestamp = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(new Date());

            String log = "App: " + packageName + " at " + timestamp + "\n";

            SharedPreferences prefs = getSharedPreferences("ForegroundPrefs", MODE_PRIVATE);
            String existingLogs = prefs.getString("foregroundLogs", "");
            prefs.edit().putString("foregroundLogs", existingLogs + log).apply();

            Log.d(TAG, "Logged: " + log);
        }


        handler.postDelayed(runnable, 5000);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "ForegroundAppService started");


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "SafeKidsChannel",
                    "SafeKids Foreground Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }

            Notification notification = new Notification.Builder(this, "SafeKidsChannel")
                    .setContentTitle("SafeKids is monitoring apps")
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .build();

            startForeground(1, notification);
        }

        handler.post(runnable);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
        Log.d(TAG, "ForegroundAppService stopped");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}