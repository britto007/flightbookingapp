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

public class FlightSchedulesActivity extends AppCompatActivity {

    private DatabaseReference flightsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_flight_schedules);

        // Initialize Firebase with explicit database URL
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        flightsRef = database.getReference("flights");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.flight_schedules_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupSchedulesList();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupSchedulesList() {
        RecyclerView recyclerView = findViewById(R.id.recycler_schedules);
        List<ScheduleItem> schedules = new ArrayList<>();
        ScheduleAdapter adapter = new ScheduleAdapter(schedules);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Load flights from Firebase
        flightsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                schedules.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    FlightItem flight = snapshot.getValue(FlightItem.class);
                    if (flight != null) {
                        // Convert FlightItem to ScheduleItem
                        // Use "Daily" as default frequency, or you can add frequency field to FlightItem
                        ScheduleItem schedule = new ScheduleItem(
                            flight.getFlightNumber(),
                            flight.getFrom(),
                            flight.getTo(),
                            flight.getDepartureTime() != null ? flight.getDepartureTime() : "",
                            flight.getArrivalTime() != null ? flight.getArrivalTime() : "",
                            "Daily" // Default frequency
                        );
                        schedules.add(schedule);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(FlightSchedulesActivity.this, 
                    "Error loading schedules: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
}
