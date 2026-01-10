package com.example.flightbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_selection);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        usersRef = database.getReference("users");

        com.google.android.material.button.MaterialButton userLoginButton = findViewById(R.id.btn_user_login);
        if (userLoginButton != null) {
            userLoginButton.setOnClickListener(v -> {

                TextInputEditText usernameField = findViewById(R.id.et_user_username);
                TextInputEditText passwordField = findViewById(R.id.et_user_password);
                
                String username = usernameField != null && usernameField.getText() != null 
                    ? usernameField.getText().toString().trim() : "";
                String password = passwordField != null && passwordField.getText() != null 
                    ? passwordField.getText().toString().trim() : "";
                
                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
                } else {
                    // Check if user exists, if not create new user
                    checkAndCreateUser(username, password);
                }
            });
        } else {
            Toast.makeText(this, "Button not found!", Toast.LENGTH_LONG).show();
        }


        com.google.android.material.button.MaterialButton adminLoginButton = findViewById(R.id.btn_admin_login);
        if (adminLoginButton != null) {
            adminLoginButton.setOnClickListener(v -> {

                TextInputEditText usernameField = findViewById(R.id.et_admin_username);
                TextInputEditText passwordField = findViewById(R.id.et_admin_password);
                
                String username = usernameField != null && usernameField.getText() != null 
                    ? usernameField.getText().toString().trim() : "";
                String password = passwordField != null && passwordField.getText() != null 
                    ? passwordField.getText().toString().trim() : "";
                
                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
                } else {
                    // Check admin credentials
                    if (username.equals("admin") && password.equals("007")) {
                        Intent intent = new Intent(LoginActivity.this, AdminHomeActivity.class);
                        intent.putExtra("username", username);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid admin credentials", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void checkAndCreateUser(String username, String password) {
        usersRef.orderByChild("username").equalTo(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // User exists, verify password
                    boolean passwordMatches = false;
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        UserItem user = snapshot.getValue(UserItem.class);
                        if (user != null && user.getPassword() != null && user.getPassword().equals(password)) {
                            // Username and password match - login successful
                            passwordMatches = true;
                            Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                            proceedToUserDashboard(username);
                            return;
                        }
                    }
                    // Username exists but password doesn't match - show error
                    if (!passwordMatches) {
                        Toast.makeText(LoginActivity.this, 
                            "Incorrect password. Please try again.", 
                            Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Username doesn't exist - create new account
                    createNewUser(username, password);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(LoginActivity.this, 
                    "Error checking user: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createNewUser(String username, String password) {
        String userKey = usersRef.push().getKey();
        if (userKey != null) {
            // Generate email from username (or can be updated later)
            String email = username.contains("@") ? username : username + "@flightbooking.com";
            
            // Get current date
            SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM, yyyy", Locale.getDefault());
            String joinDate = dateFormat.format(Calendar.getInstance().getTime());
            
            // Create user
            UserItem user = new UserItem();
            user.setKey(userKey);
            user.setUsername(username);
            user.setPassword(password);
            user.setEmail(email);
            user.setRole("User");
            user.setStatus("Active");
            user.setJoinDate(joinDate);
            
            usersRef.child(userKey).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(LoginActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    proceedToUserDashboard(username);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this, 
                        "Error creating account: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                });
        }
    }

    private void proceedToUserDashboard(String username) {
        Intent intent = new Intent(LoginActivity.this, UserDashboardActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
        finish();
    }
}

