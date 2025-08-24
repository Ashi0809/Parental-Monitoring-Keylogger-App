package com.example.finalproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CopyPasteMonitorActivity extends AppCompatActivity {

    private ListView clipboardListView;
    private ArrayList<String> clipboardList;
    private ArrayAdapter<String> adapter;
    private Button clearLogsBtn;

    private static final String PREFS_NAME = "KeystrokePrefs";
    private static final String KEY_LOG = "copyLog";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_copy_paste_monitor);

        clipboardListView = findViewById(R.id.copyListView);
        clearLogsBtn = findViewById(R.id.clearCopyLogsBtn);


        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedLogs = prefs.getString(KEY_LOG, "");


        List<String> fullLogLines = Arrays.asList(savedLogs.split("\n"));
        clipboardList = new ArrayList<>();

        for (String line : fullLogLines) {
            if (line.contains("Copied:") && !clipboardList.contains(line.trim())) {
                clipboardList.add(line.trim());
            }
        }


        adapter = new ArrayAdapter<>(this, R.layout.item_copy_paste, R.id.historyItem, clipboardList);
        clipboardListView.setAdapter(adapter);


        clearLogsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clipboardList.clear();
                adapter.notifyDataSetChanged();

                SharedPreferences.Editor editor = prefs.edit();
                editor.remove(KEY_LOG).apply();

                Toast.makeText(CopyPasteMonitorActivity.this, "Clipboard logs cleared.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}