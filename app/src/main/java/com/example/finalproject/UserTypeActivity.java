package com.example.finalproject;

import android.os.Bundle;

import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class UserTypeActivity extends AppCompatActivity {

    private Button parentButton, childButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_type);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        parentButton = findViewById(R.id.buttonParent);
        childButton = findViewById(R.id.buttonChild);

        parentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUserType("Parent");
            }
        });

        childButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUserType("Child");
            }
        });
    }

    private void saveUserType(String userType) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DocumentReference userRef = db.collection("Users").document(userId);

            Map<String, Object> userData = new HashMap<>();
            userData.put("userType", userType);

            Log.d("FirebaseDebug", "Saving userType: " + userType + " for userId: " + userId);


            userRef.update(userData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(UserTypeActivity.this, "User type updated!", Toast.LENGTH_SHORT).show();
                        if (userType.equals("Parent")) {
                            navigateToParentActivity();
                        } else {
                            navigateToChildActivity();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(UserTypeActivity.this, "Error updating user type", Toast.LENGTH_SHORT).show();
                        Log.e("FirebaseDebug", "Error updating user type", e);
                    });
        }
    }

    private void navigateToParentActivity() {
        Intent intent = new Intent(UserTypeActivity.this, ParentDashboardActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToChildActivity() {
        Intent intent = new Intent(UserTypeActivity.this, ChildDashboardActivity.class);
        startActivity(intent);
        finish();
    }
}