package com.example.flightbooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddFlightActivity extends AppCompatActivity {

    private static final String TAG = "AddFlightActivity";
    private Calendar departureDate = Calendar.getInstance();
    private Calendar arrivalDate = Calendar.getInstance();
    private Calendar departureTime = Calendar.getInstance();
    private Calendar arrivalTime = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM, yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    
    private DatabaseReference flightsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_flight);

        // Initialize Firebase with explicit database URL
        try {
            // Use the explicit database URL for your Realtime Database
            FirebaseDatabase database = FirebaseDatabase.getInstance("https://flight007009-default-rtdb.firebaseio.com/");
            flightsRef = database.getReference("flights");
            Log.d(TAG, "Firebase initialized successfully. Database URL: " + database.getReference().toString());
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage(), e);
            Toast.makeText(this, "Firebase initialization error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_flight_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupBackButton();
        setupLocationFields();
        setupDateFields();
        setupTimeFields();
        setupAircraftSpinner();
        setupSubmitButton();
    }

    private void setupBackButton() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupLocationFields() {
        AutoCompleteTextView fromField = findViewById(R.id.et_from);
        AutoCompleteTextView toField = findViewById(R.id.et_to);
        
        String[] cities = getResources().getStringArray(R.array.cities);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
        
        fromField.setAdapter(adapter);
        fromField.setThreshold(1);
        toField.setAdapter(adapter);
        toField.setThreshold(1);
    }

    private void setupDateFields() {
        arrivalDate.add(Calendar.DAY_OF_MONTH, 1);
        
        TextInputEditText departureDateField = findViewById(R.id.et_departure_date);
        TextInputEditText arrivalDateField = findViewById(R.id.et_arrival_date);
        
        departureDateField.setText(dateFormat.format(departureDate.getTime()));
        arrivalDateField.setText(dateFormat.format(arrivalDate.getTime()));
        
        departureDateField.setOnClickListener(v -> showDatePicker(departureDateField, departureDate, true));
        arrivalDateField.setOnClickListener(v -> showDatePicker(arrivalDateField, arrivalDate, false));
    }

    private void setupTimeFields() {
        arrivalTime.add(Calendar.HOUR_OF_DAY, 2);
        
        TextInputEditText departureTimeField = findViewById(R.id.et_departure_time);
        TextInputEditText arrivalTimeField = findViewById(R.id.et_arrival_time);
        
        departureTimeField.setText(timeFormat.format(departureTime.getTime()));
        arrivalTimeField.setText(timeFormat.format(arrivalTime.getTime()));
        
        departureTimeField.setOnClickListener(v -> showTimePicker(departureTimeField, departureTime));
        arrivalTimeField.setOnClickListener(v -> showTimePicker(arrivalTimeField, arrivalTime));
    }

    private void showDatePicker(TextInputEditText field, Calendar calendar, boolean isDeparture) {
        DatePickerDialog dialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                field.setText(dateFormat.format(calendar.getTime()));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void showTimePicker(TextInputEditText field, Calendar calendar) {
        TimePickerDialog dialog = new TimePickerDialog(
            this,
            (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                field.setText(timeFormat.format(calendar.getTime()));
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        );
        dialog.show();
    }

    private void setupAircraftSpinner() {
        Spinner aircraftSpinner = findViewById(R.id.spinner_aircraft);
        String[] aircraftTypes = getResources().getStringArray(R.array.aircraft_types);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, aircraftTypes) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getResources().getColor(android.R.color.white));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getResources().getColor(android.R.color.white));
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        aircraftSpinner.setAdapter(adapter);
    }

    private void setupSubmitButton() {
        MaterialButton submitButton = findViewById(R.id.btn_submit_flight);
        submitButton.setOnClickListener(v -> {
            AutoCompleteTextView fromField = findViewById(R.id.et_from);
            AutoCompleteTextView toField = findViewById(R.id.et_to);
            TextInputEditText flightNumberField = findViewById(R.id.et_flight_number);
            TextInputEditText priceField = findViewById(R.id.et_price);
            TextInputEditText departureDateField = findViewById(R.id.et_departure_date);
            TextInputEditText departureTimeField = findViewById(R.id.et_departure_time);
            TextInputEditText arrivalDateField = findViewById(R.id.et_arrival_date);
            TextInputEditText arrivalTimeField = findViewById(R.id.et_arrival_time);
            Spinner aircraftTypeSpinner = findViewById(R.id.spinner_aircraft);
            
            String from = fromField.getText() != null ? fromField.getText().toString().trim() : "";
            String to = toField.getText() != null ? toField.getText().toString().trim() : "";
            String flightNumber = flightNumberField.getText() != null ? flightNumberField.getText().toString().trim() : "";
            String price = priceField.getText() != null ? priceField.getText().toString().trim() : "";
            String departureDate = departureDateField.getText() != null ? departureDateField.getText().toString().trim() : "";
            String departureTime = departureTimeField.getText() != null ? departureTimeField.getText().toString().trim() : "";
            String arrivalDate = arrivalDateField.getText() != null ? arrivalDateField.getText().toString().trim() : "";
            String arrivalTime = arrivalTimeField.getText() != null ? arrivalTimeField.getText().toString().trim() : "";
            String aircraftType = aircraftTypeSpinner.getSelectedItem() != null ? aircraftTypeSpinner.getSelectedItem().toString() : "";
            
            if (from.isEmpty() || to.isEmpty() || flightNumber.isEmpty() || price.isEmpty() 
                || departureDate.isEmpty() || departureTime.isEmpty() || arrivalDate.isEmpty() 
                || arrivalTime.isEmpty() || aircraftType.isEmpty()) {
                Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            } else {
                try {
                    // Create FlightItem
                    FlightItem flight = new FlightItem(flightNumber, from, to, departureDate, 
                        departureTime, arrivalDate, arrivalTime, price, aircraftType);
                    
                    // Check if Firebase is initialized
                    if (flightsRef == null) {
                        Toast.makeText(this, "Firebase not initialized. Please check your connection.", Toast.LENGTH_LONG).show();
                        Log.e(TAG, "flightsRef is null");
                        return;
                    }
                    
                    // Save to Firebase
                    String key = flightsRef.push().getKey();
                    if (key != null) {
                        flight.setKey(key);
                        Log.d(TAG, "Attempting to save flight with key: " + key);
                        Log.d(TAG, "Flight details - From: '" + from + "', To: '" + to + 
                            "', FlightNumber: '" + flightNumber + "'");
                        flightsRef.child(key).setValue(flight)
                            .addOnSuccessListener(aVoid -> {
                                Log.d(TAG, "Flight saved successfully");
                                Toast.makeText(this, R.string.flight_added_successfully, Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error saving flight: " + e.getMessage(), e);
                                String errorMsg = "Error saving flight: " + e.getMessage();
                                if (e.getMessage() != null && e.getMessage().contains("PERMISSION_DENIED")) {
                                    errorMsg = "Permission denied. Please check Firebase database rules.";
                                }
                                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                            });
                    } else {
                        Log.e(TAG, "Failed to generate Firebase key");
                        Toast.makeText(this, "Error: Failed to generate flight key", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Exception while saving flight: " + e.getMessage(), e);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
