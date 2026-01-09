package com.example.flightbooking;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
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

public class MyBookingsActivity extends AppCompatActivity {

    private List<BookingItem> myBookings = new ArrayList<>();
    private BookingAdapter adapter;
    private DatabaseReference bookingsRef;
    private String username;
    private boolean deleteMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_bookings);

        // Get username and delete mode from intent
        username = getIntent().getStringExtra("username");
        deleteMode = getIntent().getBooleanExtra("deleteMode", false);
        
        if (username == null || username.isEmpty()) {
            username = "Guest";
        }

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        bookingsRef = database.getReference("bookings");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.my_bookings_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupBookingsList();
        loadMyBookings();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupBookingsList() {
        RecyclerView recyclerView = findViewById(R.id.recycler_my_bookings);
        
        // Create adapter with click listener if in delete mode
        if (deleteMode) {
            adapter = new BookingAdapter(myBookings, this::deleteBooking);
        } else {
            adapter = new BookingAdapter(myBookings);
        }
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadMyBookings() {
        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                myBookings.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    BookingItem booking = snapshot.getValue(BookingItem.class);
                    if (booking != null) {
                        booking.setKey(snapshot.getKey());
                        // Filter by username/passenger name
                        if (booking.getPassengerName() != null && 
                            booking.getPassengerName().equalsIgnoreCase(username)) {
                            myBookings.add(booking);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                // No toast messages here - list updates silently
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(MyBookingsActivity.this, 
                    "Error loading bookings: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void deleteBooking(BookingItem booking) {
        if (booking.getKey() != null) {
            new AlertDialog.Builder(this)
                .setTitle("Delete Booking")
                .setMessage("Are you sure you want to delete booking " + booking.getBookingId() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    bookingsRef.child(booking.getKey()).removeValue()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Booking deleted successfully", Toast.LENGTH_SHORT).show();
                            // Booking will be automatically removed from list due to ValueEventListener
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error deleting booking: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                        });
                })
                .setNegativeButton("Cancel", null)
                .show();
        }
    }
}

