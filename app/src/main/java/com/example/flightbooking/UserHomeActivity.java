package com.example.flightbooking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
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
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class UserHomeActivity extends AppCompatActivity {

    private TextView adultCountText;
    private TextView childCountText;
    private int adultCount = 2;
    private int childCount = 1;
    private Calendar departureCalendar = Calendar.getInstance();
    private Calendar returnCalendar = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM, yyyy", Locale.getDefault());
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_user_home);

            View rootView = findViewById(R.id.user_home_root);
            if (rootView != null) {
                ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
            }

            // username jeta dibo, profile e oita show korbe
            username = getIntent().getStringExtra("username");
            if (username == null || username.isEmpty()) {
                username = "Guest";
            }
            TextView userNameText = findViewById(R.id.tv_user_name);
            if (userNameText != null) {
                userNameText.setText(username);
            }


            View backButton = findViewById(R.id.btn_back);
            if (backButton != null) {
                backButton.setOnClickListener(v -> {
                    // Go back to user dashboard instead of login
                    Intent intent = new Intent(UserHomeActivity.this, UserDashboardActivity.class);
                    intent.putExtra("username", username);
                    startActivity(intent);
                    finish();
                });
            }

            setupLocationFields();
            setupDateFields();
            setupClassField();
            setupPassengerControls();
            setupSearchButton();
        } catch (Exception e) {
            String errorMsg = "Error: " + e.getClass().getSimpleName();
            if (e.getMessage() != null) {
                errorMsg += " - " + e.getMessage();
            }
            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            e.printStackTrace();

        }
    }

    private void setupPassengerControls() {
        adultCountText = findViewById(R.id.tv_adult_count);
        childCountText = findViewById(R.id.tv_child_count);

        findViewById(R.id.btn_adult_minus).setOnClickListener(v -> {
            if (adultCount > 1) {
                adultCount--;
                adultCountText.setText(adultCount + " Adult");
            }
        });

        findViewById(R.id.btn_adult_plus).setOnClickListener(v -> {
            adultCount++;
            adultCountText.setText(adultCount + " Adult");
        });

        findViewById(R.id.btn_child_minus).setOnClickListener(v -> {
            if (childCount > 0) {
                childCount--;
                childCountText.setText(childCount + " Child");
            }
        });

        findViewById(R.id.btn_child_plus).setOnClickListener(v -> {
            childCount++;
            childCountText.setText(childCount + " Child");
        });
    }

    private void setupLocationFields() {

        AutoCompleteTextView fromField = findViewById(R.id.et_from);
        if (fromField != null) {
            String[] cities = getResources().getStringArray(R.array.cities);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
            fromField.setAdapter(adapter);
            fromField.setThreshold(1);
        }


        AutoCompleteTextView toField = findViewById(R.id.et_to);
        if (toField != null) {
            String[] cities = getResources().getStringArray(R.array.cities);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cities);
            toField.setAdapter(adapter);
            toField.setThreshold(1);
        }
    }

    private void setupDateFields() {

        returnCalendar.add(Calendar.DAY_OF_MONTH, 5);
        
        TextInputEditText departureDateField = findViewById(R.id.et_departure_date);
        TextInputEditText returnDateField = findViewById(R.id.et_return_date);
        
        if (departureDateField != null) {
            departureDateField.setText(dateFormat.format(departureCalendar.getTime()));
            departureDateField.setOnClickListener(v -> showDatePicker(departureDateField, departureCalendar, true));
        }
        
        if (returnDateField != null) {
            returnDateField.setText(dateFormat.format(returnCalendar.getTime()));
            returnDateField.setOnClickListener(v -> showDatePicker(returnDateField, returnCalendar, false));
        }
    }

    private void showDatePicker(TextInputEditText dateField, Calendar calendar, boolean isDeparture) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                dateField.setText(dateFormat.format(calendar.getTime()));
                
                // jodi return date departure date er por hoy
                if (isDeparture && calendar.after(returnCalendar)) {
                    returnCalendar.setTime(calendar.getTime());
                    returnCalendar.add(Calendar.DAY_OF_MONTH, 1);
                    TextInputEditText returnField = findViewById(R.id.et_return_date);
                    if (returnField != null) {
                        returnField.setText(dateFormat.format(returnCalendar.getTime()));
                    }
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // minimum date ajker
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void setupClassField() {
        Spinner classSpinner = findViewById(R.id.spinner_class);
        if (classSpinner != null) {
            String[] classes = getResources().getStringArray(R.array.flight_classes);
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, classes) {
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
            classSpinner.setAdapter(adapter);
            

            for (int i = 0; i < classes.length; i++) {
                if (classes[i].equals("Business class")) {
                    classSpinner.setSelection(i);
                    break;
                }
            }
        }
    }

    private void setupSearchButton() {
        MaterialButton searchButton = findViewById(R.id.btn_search_flights);
        searchButton.setOnClickListener(v -> {
            AutoCompleteTextView fromField = findViewById(R.id.et_from);
            AutoCompleteTextView toField = findViewById(R.id.et_to);
            TextInputEditText departureDateField = findViewById(R.id.et_departure_date);
            Spinner classSpinner = findViewById(R.id.spinner_class);
            
            String from = fromField != null && fromField.getText() != null ? fromField.getText().toString().trim() : "";
            String to = toField != null && toField.getText() != null ? toField.getText().toString().trim() : "";
            String date = departureDateField != null && departureDateField.getText() != null ? 
                departureDateField.getText().toString().trim() : "";
            String flightClass = classSpinner != null && classSpinner.getSelectedItem() != null ? 
                classSpinner.getSelectedItem().toString() : "";
            
            if (from.isEmpty() || to.isEmpty()) {
                Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            } else {
                // Get username for booking
                String username = getIntent().getStringExtra("username");
                if (username == null || username.isEmpty()) {
                    username = "Guest";
                }
                
                // Start search results activity
                Intent intent = new Intent(this, FlightSearchResultsActivity.class);
                intent.putExtra("from", from);
                intent.putExtra("to", to);
                intent.putExtra("date", date);
                intent.putExtra("class", flightClass);
                intent.putExtra("passengerName", username);
                intent.putExtra("adultCount", adultCount);
                intent.putExtra("childCount", childCount);
                startActivity(intent);
            }
        });
    }

}

