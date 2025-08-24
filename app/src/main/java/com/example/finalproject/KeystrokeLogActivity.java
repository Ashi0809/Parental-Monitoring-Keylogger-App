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

public class KeystrokeLogActivity extends AppCompatActivity {

    private TextView keystrokeTextView;
    private Button clearButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_keystroke_log);

        keystrokeTextView = findViewById(R.id.keystrokeTextView);
        clearButton = findViewById(R.id.clearButton);

        keystrokeTextView.setMovementMethod(new ScrollingMovementMethod());


        SharedPreferences prefs = getSharedPreferences("KeystrokePrefs", Context.MODE_PRIVATE);
        String logData = prefs.getString("keystrokeLog", "No keystrokes recorded yet.");
        keystrokeTextView.setText(logData);


        clearButton.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove("keystrokeLog");
            editor.apply();
            keystrokeTextView.setText("Logs cleared.");
            Toast.makeText(this, "Keystroke logs cleared", Toast.LENGTH_SHORT).show();
        });
    }
}