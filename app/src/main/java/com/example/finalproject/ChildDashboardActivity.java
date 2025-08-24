package com.example.finalproject;

import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ChildDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private EditText parentEmailInput;
    private Button sendRequestBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("ChildDashboard", "ChildDashboardActivity: onCreate STARTED");

        setContentView(R.layout.activity_child_dashboard);
        Log.d("ChildDashboard", "ChildDashboardActivity: setContentView DONE");


        ContextCompat.startForegroundService(this, new Intent(this, ForegroundAppService.class));


        if (!hasUsageStatsPermission()) {
            Intent intent = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
            Toast.makeText(this, "Please enable usage access permission", Toast.LENGTH_LONG).show();
            startActivity(intent);
        }

        ContextCompat.startForegroundService(this, new Intent(this, ForegroundAppService.class));

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User is null. Logging out.", Toast.LENGTH_LONG).show();
            finish();
            return;
        } else {
            Toast.makeText(this, "Child login OK: " + user.getEmail(), Toast.LENGTH_SHORT).show();
        }

        parentEmailInput = findViewById(R.id.parentEmailInput);
        sendRequestBtn = findViewById(R.id.sendRequestBtn);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        sendRequestBtn.setOnClickListener(view -> {
            String parentEmail = parentEmailInput.getText().toString().trim();
            if (!parentEmail.isEmpty()) {
                sendPairRequest(parentEmail);
            } else {
                Toast.makeText(this, "Enter parent's email", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private boolean hasUsageStatsPermission() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                getPackageName()
        );
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void sendPairRequest(String parentEmail) {
        db.collection("Users")
                .whereEqualTo("email", parentEmail)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        String parentId = querySnapshot.getDocuments().get(0).getId();
                        createPairingRequest(parentId);
                    } else {
                        Toast.makeText(this, "Parent not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error finding parent", Toast.LENGTH_SHORT).show()
                );
    }
    private void createPairingRequest(String parentId) {
        String childId = auth.getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("parentId", parentId);
        data.put("childId", childId);
        data.put("status", "approved");

        db.collection("Pairings")
                .add(data)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(this, "Pairing request sent", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to send request", Toast.LENGTH_SHORT).show()
                );
    }
}