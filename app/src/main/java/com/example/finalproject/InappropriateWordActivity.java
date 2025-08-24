package com.example.finalproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class InappropriateWordActivity extends AppCompatActivity {

    private TextView flaggedWordsTextView;
    private Button clearButton;

    private static final String PREFS_NAME = "KeystrokePrefs";
    private static final String KEY_FLAGGED = "inappropriateLog";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inappropriate_word);

        flaggedWordsTextView = findViewById(R.id.flaggedWordsTextView);
        clearButton = findViewById(R.id.clearFlaggedWordsButton);

        flaggedWordsTextView.setMovementMethod(new ScrollingMovementMethod());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String flagged = prefs.getString(KEY_FLAGGED, "No inappropriate words detected.");
        flaggedWordsTextView.setText(flagged);

        clearButton.setOnClickListener(v -> {
            prefs.edit().remove(KEY_FLAGGED).apply();
            flaggedWordsTextView.setText("No inappropriate words detected.");
            Toast.makeText(InappropriateWordActivity.this, "Flagged words log cleared", Toast.LENGTH_SHORT).show();
        });
    }
}