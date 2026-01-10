package com.example.flightbooking;

import android.os.Bundle;
import android.widget.TextView;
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

public class ViewBookingsActivity extends AppCompatActivity {

    private List<BookingItem> bookings = new ArrayList<>();
    private BookingAdapter adapter;
    private DatabaseReference bookingsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bookings);

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        bookingsRef = database.getReference("bookings");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.view_bookings_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupBookingsList();
        loadBookingsFromFirebase();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupBookingsList() {
        RecyclerView recyclerView = findViewById(R.id.recycler_bookings);
        adapter = new BookingAdapter(bookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadBookingsFromFirebase() {
        bookingsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                bookings.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    BookingItem booking = snapshot.getValue(BookingItem.class);
                    if (booking != null) {
                        booking.setKey(snapshot.getKey());
                        bookings.add(booking);
                    }
                }
                adapter.notifyDataSetChanged();
                
                // Show count
                if (bookings.size() > 0) {
                    Toast.makeText(ViewBookingsActivity.this, 
                        "Loaded " + bookings.size() + " booking(s)", 
                        Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ViewBookingsActivity.this, 
                        "No bookings found", 
                        Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ViewBookingsActivity.this, 
                    "Error loading bookings: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
}

