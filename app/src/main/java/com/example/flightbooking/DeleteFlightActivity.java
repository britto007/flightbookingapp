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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DeleteFlightActivity extends AppCompatActivity {

    private List<FlightItem> flightList = new ArrayList<>();
    private FlightAdapter adapter;
    private DatabaseReference flightsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delete_flight);

        // Initialize Firebase with explicit database URL
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        flightsRef = database.getReference("flights");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.delete_flight_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupFlightList();
        loadFlightsFromFirebase();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupFlightList() {
        RecyclerView recyclerView = findViewById(R.id.recycler_flights);
        adapter = new FlightAdapter(flightList, this::showDeleteDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadFlightsFromFirebase() {
        flightsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                flightList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    FlightItem flight = snapshot.getValue(FlightItem.class);
                    if (flight != null) {
                        flight.setKey(snapshot.getKey());
                        flightList.add(flight);
                    }
                }
                adapter.notifyDataSetChanged();
                // Show count of loaded flights
                if (flightList.size() > 0) {
                    Toast.makeText(DeleteFlightActivity.this, 
                        "Loaded " + flightList.size() + " flight(s) from database", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(DeleteFlightActivity.this, 
                        "No flights found in database", 
                        Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(DeleteFlightActivity.this, 
                    "Error loading flights: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteDialog(FlightItem flight) {
        new AlertDialog.Builder(this)
            .setTitle(R.string.delete_flight)
            .setMessage(getString(R.string.confirm_delete_flight, flight.getFlightNumber()))
            .setPositiveButton(R.string.delete, (dialog, which) -> {
                if (flight.getKey() != null) {
                    flightsRef.child(flight.getKey()).removeValue()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, R.string.flight_deleted_successfully, Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                }
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }
}
