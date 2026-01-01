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

public class AdminHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_admin_home);

            View rootView = findViewById(R.id.admin_home_root);
            if (rootView != null) {
                ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
            }

            // username display korbo
            String username = getIntent().getStringExtra("username");
            if (username != null && !username.isEmpty()) {
                TextView userNameText = findViewById(R.id.tv_admin_name);
                if (userNameText != null) {
                    userNameText.setText(username);
                }
            }


            View backButton = findViewById(R.id.btn_back);
            if (backButton != null) {
                backButton.setOnClickListener(v -> {
                    Intent intent = new Intent(AdminHomeActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                });
            }

            setupAdminFeatures();
        } catch (Exception e) {
            String errorMsg = "Error: " + e.getClass().getSimpleName();
            if (e.getMessage() != null) {
                errorMsg += " - " + e.getMessage();
            }
            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void setupAdminFeatures() {

        findViewById(R.id.card_add_flight).setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, AddFlightActivity.class));
        });


        findViewById(R.id.card_delete_flight).setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, DeleteFlightActivity.class));
        });


        findViewById(R.id.card_view_bookings).setOnClickListener(v -> {
            Toast.makeText(this, "View Bookings button pressed", Toast.LENGTH_SHORT).show();
        });


        findViewById(R.id.card_manage_passengers).setOnClickListener(v -> {
            Toast.makeText(this, "Manage Passengers button pressed", Toast.LENGTH_SHORT).show();
        });


        findViewById(R.id.card_flight_schedules).setOnClickListener(v -> {
            startActivity(new Intent(AdminHomeActivity.this, FlightSchedulesActivity.class));
        });


        findViewById(R.id.card_manage_users).setOnClickListener(v -> {
            Toast.makeText(this, "Manage Users button pressed", Toast.LENGTH_SHORT).show();
        });
    }
}

