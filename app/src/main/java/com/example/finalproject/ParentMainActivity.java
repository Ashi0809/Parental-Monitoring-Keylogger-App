package com.example.finalproject;

import android.os.Bundle;
import android.widget.Toast;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

public class ParentMainActivity extends AppCompatActivity {

    private LinearLayout inappropriateBanner;
    private ImageButton bannerCloseBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_main);


        String childId = getIntent().getStringExtra("childId");
        if (childId == null || childId.isEmpty()) {
            Toast.makeText(this, "Error: No child selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        inappropriateBanner = findViewById(R.id.inappropriateBanner);
        bannerCloseBtn = findViewById(R.id.bannerCloseBtn);

        SharedPreferences prefs = getSharedPreferences("KeystrokePrefs", MODE_PRIVATE);
        String flagged = prefs.getString("inappropriateLog", "");

        if (flagged != null && !flagged.trim().isEmpty()) {
            inappropriateBanner.setVisibility(View.VISIBLE);
        }

        bannerCloseBtn.setOnClickListener(v -> inappropriateBanner.setVisibility(View.GONE));


        findViewById(R.id.btnKeystroke).setOnClickListener(v -> {
            Intent intent = new Intent(ParentMainActivity.this, KeystrokeLogActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnForeground).setOnClickListener(v -> {
            Intent intent = new Intent(ParentMainActivity.this, ForegroundLogActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnSearchQuery).setOnClickListener(v -> {
            Intent intent = new Intent(ParentMainActivity.this, SearchQueryLogActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnAppUsage).setOnClickListener(v -> {
            Intent intent = new Intent(ParentMainActivity.this, AppUsageStatsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnBrowser).setOnClickListener(v -> {
            Intent intent = new Intent(ParentMainActivity.this, CopyPasteMonitorActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnWordDetect).setOnClickListener(v -> {
            Intent intent = new Intent(ParentMainActivity.this, InappropriateWordActivity.class);
            startActivity(intent);
        });
    }
}