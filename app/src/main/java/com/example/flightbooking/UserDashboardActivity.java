package com.example.flightbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class UserDashboardActivity extends AppCompatActivity {

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_user_dashboard);

            // Get username from intent
            username = getIntent().getStringExtra("username");
            if (username == null || username.isEmpty()) {
                username = "Guest";
            }

            View rootView = findViewById(R.id.user_dashboard_root);
            if (rootView != null) {
                ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
            }

            // Display username
            TextView userNameText = findViewById(R.id.tv_user_name);
            if (userNameText != null) {
                userNameText.setText(username);
            }

            // Back button
            View backButton = findViewById(R.id.btn_back);
            if (backButton != null) {
                backButton.setOnClickListener(v -> {
                    Intent intent = new Intent(UserDashboardActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                });
            }

            setupUserFeatures();
        } catch (Exception e) {
            String errorMsg = "Error: " + e.getClass().getSimpleName();
            if (e.getMessage() != null) {
                errorMsg += " - " + e.getMessage();
            }
            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void setupUserFeatures() {
        // Book a Flight
        findViewById(R.id.card_book_flight).setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UserHomeActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        // See My Bookings
        findViewById(R.id.card_my_bookings).setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, MyBookingsActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        // Delete Booking
        findViewById(R.id.card_delete_booking).setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, MyBookingsActivity.class);
            intent.putExtra("username", username);
            intent.putExtra("deleteMode", true);
            startActivity(intent);
        });
    }
}

