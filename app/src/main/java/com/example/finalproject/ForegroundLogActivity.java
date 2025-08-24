package com.example.finalproject;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ForegroundLogActivity extends AppCompatActivity {

    private TextView foregroundTextView;
    private Button clearButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_foreground_log);

        foregroundTextView = findViewById(R.id.foregroundTextView);
        clearButton = findViewById(R.id.clearButton);
        foregroundTextView.setMovementMethod(new ScrollingMovementMethod());


        SharedPreferences prefs = getSharedPreferences("ForegroundPrefs", Context.MODE_PRIVATE);
        String logData = prefs.getString("foregroundLogs", "");


        if (logData != null && !logData.isEmpty()) {
            String[] lines = logData.split("\n");
            StringBuilder formatted = new StringBuilder();
            for (String line : lines) {
                formatted.append("🟢 ").append(line).append("\n");
            }
            foregroundTextView.setText(formatted.toString());
        } else {
            foregroundTextView.setText("No foreground app logs available.");
        }


        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().remove("foregroundLog").apply();
                foregroundTextView.setText("No foreground app logs available.");
            }
        });
    }
}
