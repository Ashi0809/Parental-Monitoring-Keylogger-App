package com.example.finalproject;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SearchQueryLogActivity extends AppCompatActivity {

    private TextView searchLogTextView;
    private Button clearSearchLogButton;

    private static final String PREFS_NAME = "KeystrokePrefs";
    private static final String KEY_LOG = "searchLog";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_query_log);

        searchLogTextView = findViewById(R.id.searchLogTextView);
        clearSearchLogButton = findViewById(R.id.clearLogsBtn);
        searchLogTextView.setMovementMethod(new ScrollingMovementMethod());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String fullLog = prefs.getString(KEY_LOG, "");


        StringBuilder filteredLog = new StringBuilder();
        if (fullLog != null && !fullLog.isEmpty()) {
            String[] entries = fullLog.split("\n");
            for (String line : entries) {
                if (line.startsWith("SearchQuery:")) {
                    filteredLog.append("🔍 ").append(line).append("\n");
                }
            }
        }

        searchLogTextView.setText(filteredLog.length() > 0
                ? filteredLog.toString()
                : "No search queries found.");

        clearSearchLogButton.setOnClickListener(v -> {
            prefs.edit().remove(KEY_LOG).apply();
            searchLogTextView.setText("No search queries found.");
            Toast.makeText(this, "Search logs cleared", Toast.LENGTH_SHORT).show();
        });
    }
}