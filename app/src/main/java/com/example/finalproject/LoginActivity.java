package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView registerTextView;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        emailEditText = findViewById(R.id.editTextEmail);
        passwordEditText = findViewById(R.id.editTextPassword);
        loginButton = findViewById(R.id.button);
        registerTextView = findViewById(R.id.textView3);

        loginButton.setOnClickListener(v -> validateLogin());

        registerTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void validateLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }


        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        Log.d("LoginActivity", "User logged in: " + user.getEmail());
                        fetchUserTypeAndRedirect(user.getUid());
                    } else {
                        Log.e("LoginActivity", "User is null after login");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LoginActivity", "Login failed: " + e.getMessage());
                    Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchUserTypeAndRedirect(String userId) {
        DocumentReference userRef = db.collection("Users").document(userId);

        userRef.get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userType = documentSnapshot.getString("userType");
                        Log.d("FirebaseDebug", "Retrieved userType: " + userType);

                        if (userType != null) {
                            if (userType.equals("pending")) {

                                Intent intent = new Intent(LoginActivity.this, UserTypeActivity.class);
                                startActivity(intent);
                                finish();
                            } else {

                                redirectUser(userType);
                            }
                        } else {
                            Toast.makeText(LoginActivity.this, "Invalid user type!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "User not found in database", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
                    Log.e("FirebaseDebug", "Error fetching user data", e);
                });
    }

    private void redirectUser(String userType) {
        Intent intent;
        if ("Parent".equals(userType)) {
            intent = new Intent(LoginActivity.this, ParentDashboardActivity.class);
        } else if ("Child".equals(userType)) {
            intent = new Intent(LoginActivity.this, ChildDashboardActivity.class);
        } else {
            Toast.makeText(this, "Invalid user type!", Toast.LENGTH_SHORT).show();
            Log.e("LoginActivity", "Invalid userType: " + userType);
            return;
        }
        Log.d("LoginActivity", "Redirecting to: " + userType);
        startActivity(intent);
        new Handler().postDelayed(() -> finish(), 300);
    }
}
