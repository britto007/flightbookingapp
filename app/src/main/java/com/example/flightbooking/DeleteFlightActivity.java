package com.example.flightbooking;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class DeleteFlightActivity extends AppCompatActivity {

    private List<FlightItem> flightList = new ArrayList<>();
    private FlightAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delete_flight);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.delete_flight_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupFlightList();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupFlightList() {

        flightList.add(new FlightItem("AA101", "New York, USA", "Los Angeles, USA", "15 Jun, 2024", "08:00"));
        flightList.add(new FlightItem("DL205", "London, UK", "Paris, France", "16 Jun, 2024", "14:30"));
        flightList.add(new FlightItem("UA310", "Tokyo, Japan", "Singapore", "17 Jun, 2024", "10:15"));
        flightList.add(new FlightItem("BA450", "Dubai, UAE", "Mumbai, India", "18 Jun, 2024", "22:00"));
        flightList.add(new FlightItem("QF520", "Sydney, Australia", "Melbourne, Australia", "19 Jun, 2024", "06:45"));

        RecyclerView recyclerView = findViewById(R.id.recycler_flights);
        adapter = new FlightAdapter(flightList, this::showDeleteDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void showDeleteDialog(FlightItem flight) {
        new AlertDialog.Builder(this)
            .setTitle(R.string.delete_flight)
            .setMessage(getString(R.string.confirm_delete_flight, flight.getFlightNumber()))
            .setPositiveButton(R.string.delete, (dialog, which) -> {
                flightList.remove(flight);
                adapter.notifyDataSetChanged();
                Toast.makeText(this, R.string.flight_deleted_successfully, Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }
}

