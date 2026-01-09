package com.example.flightbooking;

import android.content.Intent;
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
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class FlightSearchResultsActivity extends AppCompatActivity {

    private static final String TAG = "FlightSearchResults";
    private List<FlightItem> searchResults = new ArrayList<>();
    private FlightAdapter adapter;
    private DatabaseReference flightsRef;
    private String searchFrom;
    private String searchTo;
    private String searchDate;
    private String searchClass;
    private String passengerName;
    private int adultCount;
    private int childCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_flight_search_results);

        // Get search parameters from intent
        searchFrom = getIntent().getStringExtra("from");
        searchTo = getIntent().getStringExtra("to");
        searchDate = getIntent().getStringExtra("date");
        searchClass = getIntent().getStringExtra("class");
        passengerName = getIntent().getStringExtra("passengerName");
        adultCount = getIntent().getIntExtra("adultCount", 1);
        childCount = getIntent().getIntExtra("childCount", 0);

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
        flightsRef = database.getReference("flights");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.search_results_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupResultsList();
        searchFlights();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupResultsList() {
        RecyclerView recyclerView = findViewById(R.id.recycler_search_results);
        adapter = new FlightAdapter(searchResults, this::onFlightSelected);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void searchFlights() {
        TextView noResultsText = findViewById(R.id.tv_no_results);
        
        // Normalize search terms (trim and lowercase)
        String normalizedSearchFrom = (searchFrom != null ? searchFrom.trim() : "").toLowerCase();
        String normalizedSearchTo = (searchTo != null ? searchTo.trim() : "").toLowerCase();
        
        Log.d(TAG, "Searching for flights from: '" + normalizedSearchFrom + "' to: '" + normalizedSearchTo + "'");
        
        flightsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                searchResults.clear();
                int totalFlights = 0;
                
                if (!dataSnapshot.exists()) {
                    Log.d(TAG, "No flights found in database");
                    adapter.notifyDataSetChanged();
                    if (noResultsText != null) {
                        noResultsText.setVisibility(android.view.View.VISIBLE);
                    }
                    Toast.makeText(FlightSearchResultsActivity.this, 
                        "No flights found in database", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    totalFlights++;
                    FlightItem flight = snapshot.getValue(FlightItem.class);
                    if (flight != null) {
                        flight.setKey(snapshot.getKey());
                        
                        // Normalize flight data
                        String flightFrom = (flight.getFrom() != null ? flight.getFrom().trim() : "").toLowerCase();
                        String flightTo = (flight.getTo() != null ? flight.getTo().trim() : "").toLowerCase();
                        
                        Log.d(TAG, "Checking flight: " + flight.getFlightNumber() + 
                            " | From: '" + flightFrom + "' | To: '" + flightTo + "'");
                        
                        // Improved matching: check if either string contains the other (bidirectional)
                        boolean fromMatches = matchesLocation(flightFrom, normalizedSearchFrom);
                        boolean toMatches = matchesLocation(flightTo, normalizedSearchTo);
                        
                        Log.d(TAG, "Flight " + flight.getFlightNumber() + 
                            " | From matches: " + fromMatches + " | To matches: " + toMatches);
                        
                        if (fromMatches && toMatches) {
                            searchResults.add(flight);
                            Log.d(TAG, "Flight " + flight.getFlightNumber() + " added to results");
                        }
                    }
                }
                
                Log.d(TAG, "Total flights in database: " + totalFlights);
                Log.d(TAG, "Matching flights found: " + searchResults.size());
                
                adapter.notifyDataSetChanged();
                
                // Show/hide no results message
                if (searchResults.isEmpty()) {
                    if (noResultsText != null) {
                        noResultsText.setVisibility(android.view.View.VISIBLE);
                    }
                    Toast.makeText(FlightSearchResultsActivity.this, 
                        "No flights found matching your search", Toast.LENGTH_SHORT).show();
                } else {
                    if (noResultsText != null) {
                        noResultsText.setVisibility(android.view.View.GONE);
                    }
                    Toast.makeText(FlightSearchResultsActivity.this, 
                        "Found " + searchResults.size() + " flight(s)", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Error searching flights: " + databaseError.getMessage());
                Toast.makeText(FlightSearchResultsActivity.this, 
                    "Error searching flights: " + databaseError.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Matches two location strings bidirectionally.
     * Returns true if either string contains the other (case-insensitive).
     * This handles cases where:
     * - Flight has "New York" and search is "New York, USA"
     * - Flight has "New York, USA" and search is "New York"
     * - Both are exactly the same
     */
    private boolean matchesLocation(String flightLocation, String searchLocation) {
        if (flightLocation == null || flightLocation.isEmpty() || 
            searchLocation == null || searchLocation.isEmpty()) {
            return false;
        }
        
        // Exact match (case-insensitive)
        if (flightLocation.equals(searchLocation)) {
            return true;
        }
        
        // Bidirectional contains check
        // Check if flight location contains search location
        if (flightLocation.contains(searchLocation)) {
            return true;
        }
        
        // Check if search location contains flight location
        if (searchLocation.contains(flightLocation)) {
            return true;
        }
        
        return false;
    }

    private void onFlightSelected(FlightItem flight) {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Confirm Booking")
            .setMessage("Confirm booking for flight " + flight.getFlightNumber() + 
                " from " + flight.getFrom() + " to " + flight.getTo() + "?")
            .setPositiveButton("Confirm", (dialog, which) -> {
                confirmBooking(flight);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void confirmBooking(FlightItem flight) {
        // Save booking to Firebase
        DatabaseReference bookingsRef = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/")
            .getReference("bookings");
        
        String bookingKey = bookingsRef.push().getKey();
        if (bookingKey != null) {
            // Generate booking ID
            String bookingId = "BK" + String.format("%03d", (int)(Math.random() * 1000));
            
            // Create booking
            BookingItem booking = new BookingItem();
            booking.setBookingId(bookingId);
            booking.setPassengerName(passengerName != null ? passengerName : "Guest");
            booking.setFlightNumber(flight.getFlightNumber());
            booking.setRoute(flight.getFrom() + " → " + flight.getTo());
            booking.setDate(flight.getDepartureDate() != null ? flight.getDepartureDate() : searchDate);
            booking.setStatus("Confirmed");
            booking.setSeatClass(searchClass != null ? searchClass : "Economy");
            booking.setPhone(""); // Can be added later
            booking.setKey(bookingKey);
            booking.setAdults(adultCount);
            booking.setChildren(childCount);
            
            bookingsRef.child(bookingKey).setValue(booking)
                .addOnSuccessListener(aVoid -> {
                    // Show success toast
                    Toast.makeText(this, "Booking successful", Toast.LENGTH_SHORT).show();
                    // Navigate to user dashboard
                    Intent intent = new Intent(this, UserDashboardActivity.class);
                    intent.putExtra("username", passengerName);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error confirming booking: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                });
        }
    }
}

