package com.example.flightbooking;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private List<UserItem> users = new ArrayList<>();
    private UserAdapter adapter;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_users);

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        usersRef = database.getReference("users");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.manage_users_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupUsersList();
        loadUsersFromFirebase();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupUsersList() {
        RecyclerView recyclerView = findViewById(R.id.recycler_users);
        adapter = new UserAdapter(users);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadUsersFromFirebase() {
        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                users.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    UserItem user = snapshot.getValue(UserItem.class);
                    if (user != null) {
                        user.setKey(snapshot.getKey());
                        users.add(user);
                    }
                }
                adapter.notifyDataSetChanged();
                
                // Show count
                if (users.size() > 0) {
                    Toast.makeText(ManageUsersActivity.this, 
                        "Loaded " + users.size() + " user(s)", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ManageUsersActivity.this, 
                        "No users found", 
                        Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ManageUsersActivity.this, 
                    "Error loading users: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
}

