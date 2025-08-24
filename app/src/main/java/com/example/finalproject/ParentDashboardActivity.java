package com.example.finalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.List;

public class ParentDashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private RecyclerView childListRecyclerView;
    private ChildAdapter adapter;
    private final List<ChildModel> childList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_dashboard);

        childListRecyclerView = findViewById(R.id.childListRecyclerView);
        childListRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ChildAdapter(childList, child -> {
            Intent intent = new Intent(ParentDashboardActivity.this, ParentMainActivity.class);
            intent.putExtra("childId", child.getId());
            startActivity(intent);
        });
        childListRecyclerView.setAdapter(adapter);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        fetchConnectedChildren();
    }

    private void fetchConnectedChildren() {
        String parentId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        if (parentId == null) {
            Toast.makeText(this, "Parent not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("Pairings")
                .whereEqualTo("parentId", parentId)
                .whereEqualTo("status", "approved")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    childList.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String childId = doc.getString("childId");
                        fetchChildDetails(childId);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load children", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchChildDetails(String childId) {
        db.collection("Users").document(childId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String username = doc.getString("username");
                        ChildModel child = new ChildModel(childId, username);
                        childList.add(child);
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}