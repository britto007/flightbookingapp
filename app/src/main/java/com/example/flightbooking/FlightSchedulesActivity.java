package com.example.flightbooking;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FlightSchedulesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_flight_schedules);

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
        List<ScheduleItem> schedules = new ArrayList<>();

        schedules.add(new ScheduleItem("AA101", "New York", "Los Angeles", "08:00", "11:30", "Daily"));
        schedules.add(new ScheduleItem("DL205", "London", "Paris", "14:30", "16:00", "Daily"));
        schedules.add(new ScheduleItem("UA310", "Tokyo", "Singapore", "10:15", "16:45", "Mon, Wed, Fri"));
        schedules.add(new ScheduleItem("BA450", "Dubai", "Mumbai", "22:00", "02:30", "Daily"));
        schedules.add(new ScheduleItem("QF520", "Sydney", "Melbourne", "06:45", "08:15", "Daily"));
        schedules.add(new ScheduleItem("LH330", "Berlin", "Rome", "09:20", "11:40", "Daily"));
        schedules.add(new ScheduleItem("AF225", "Paris", "Barcelona", "12:00", "13:30", "Daily"));
        schedules.add(new ScheduleItem("EK410", "Dubai", "Hong Kong", "03:15", "14:20", "Daily"));
        schedules.add(new ScheduleItem("SQ215", "Singapore", "Bangkok", "08:30", "10:00", "Daily"));
        schedules.add(new ScheduleItem("CX305", "Hong Kong", "Seoul", "13:45", "17:20", "Daily"));
        schedules.add(new ScheduleItem("JL520", "Tokyo", "Sydney", "20:00", "08:30", "Daily"));
        schedules.add(new ScheduleItem("QF610", "Melbourne", "Auckland", "10:00", "15:30", "Daily"));
        schedules.add(new ScheduleItem("AC720", "Toronto", "Vancouver", "07:00", "09:30", "Daily"));
        schedules.add(new ScheduleItem("WS805", "Calgary", "Toronto", "11:15", "16:45", "Daily"));
        schedules.add(new ScheduleItem("AS120", "Seattle", "San Francisco", "06:30", "08:45", "Daily"));
        schedules.add(new ScheduleItem("DL340", "Atlanta", "Miami", "14:00", "16:30", "Daily"));
        schedules.add(new ScheduleItem("UA450", "Chicago", "Denver", "09:00", "11:15", "Daily"));
        schedules.add(new ScheduleItem("AA560", "Dallas", "Phoenix", "13:20", "15:10", "Daily"));
        schedules.add(new ScheduleItem("WN230", "Las Vegas", "Los Angeles", "10:30", "11:45", "Daily"));
        schedules.add(new ScheduleItem("B6120", "New York", "Boston", "07:15", "08:30", "Daily"));

        RecyclerView recyclerView = findViewById(R.id.recycler_schedules);
        ScheduleAdapter adapter = new ScheduleAdapter(schedules);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
}

