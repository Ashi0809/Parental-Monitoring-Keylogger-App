package com.example.finalproject;

import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class AppUsageStatsActivity extends AppCompatActivity {

    private TextView usageStatsTextView;
    private Button clearUsageBtn;

    private static final String PREFS_NAME = "KeystrokePrefs";
    private static final String KEY_LOG = "logData";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_usage_stats);

        usageStatsTextView = findViewById(R.id.usageStatsTextView);
        clearUsageBtn = findViewById(R.id.clearUsageBtn);

        if (!hasUsageStatsPermission(this)) {
            Toast.makeText(this, "Grant Usage Access to SafeKids", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
            return;
        }

        showUsageStats();

        clearUsageBtn.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().remove(KEY_LOG).apply();
            usageStatsTextView.setText("No usage data found.");
        });
    }

    private void showUsageStats() {
        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);

        long endTime = System.currentTimeMillis();
        long startTime = endTime - 1000 * 60 * 60 * 24;

        List<UsageStats> usageStatsList = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY, startTime, endTime);

        if (usageStatsList == null || usageStatsList.isEmpty()) {
            usageStatsTextView.setText("No usage data found.");
            return;
        }


        Collections.sort(usageStatsList, (a, b) ->
                Long.compare(b.getTotalTimeInForeground(), a.getTotalTimeInForeground()));

        StringBuilder usageLog = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

        for (UsageStats stats : usageStatsList) {
            long totalTime = stats.getTotalTimeInForeground();
            if (totalTime > 0) {
                String pkg = stats.getPackageName();
                String formattedTime = formatMillis(totalTime);
                usageLog.append("📱 ").append(pkg).append(": ").append(formattedTime).append("\n");
            }
        }

        usageStatsTextView.setText(usageLog.toString());
    }

    private String formatMillis(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        return String.format(Locale.getDefault(), "%02dh %02dm", hours, minutes % 60);
    }

    private boolean hasUsageStatsPermission(Context context) {
        AppOpsManager appOps = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                Binder.getCallingUid(), context.getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }
}
