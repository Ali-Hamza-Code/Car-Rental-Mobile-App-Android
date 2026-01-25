package com.example.carrentalcompany;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.example.carrentalcompany.models.Location;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * BookingActivity
 * This activity allows the user to create a new booking
 */
public class BookingActivity extends AppCompatActivity {

    // UI Components
    private Toolbar toolbar;
    private ImageView carImage;
    private TextView carName, totalDays, totalPrice;
    private TextView pickupDateText, pickupTimeText, dropoffDateText, dropoffTimeText;
    private Spinner pickupLocationSpinner, dropoffLocationSpinner;
    private EditText notesInput;
    private Button proceedButton;
    private ProgressBar progressBar;

    // Helpers
    private SessionManager sessionManager;
    private List<Location> locations = new ArrayList<>();

    // Data
    private int carId;
    private double carDailyPrice;
    private String carNameValue = "";
    private String carImageUrl = "";

    // Calculated
    private int daysCount = 1;
    private double totalPriceValue = 0;

    // Date & Time
    private Calendar pickupDate = Calendar.getInstance();
    private Calendar dropoffDate = Calendar.getInstance();
    private Calendar pickupTime = Calendar.getInstance();
    private Calendar dropoffTime = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadCarInfo();
        setupPickers();
        loadLocations();
        setupListeners();
    }

    // Link XML views with Java
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        carImage = findViewById(R.id.carImage);
        carName = findViewById(R.id.carName);
        totalDays = findViewById(R.id.totalDays);
        totalPrice = findViewById(R.id.totalPrice);
        pickupDateText = findViewById(R.id.pickupDateText);
        pickupTimeText = findViewById(R.id.pickupTimeText);
        dropoffDateText = findViewById(R.id.dropoffDateText);
        dropoffTimeText = findViewById(R.id.dropoffTimeText);
        pickupLocationSpinner = findViewById(R.id.pickupLocationSpinner);
        dropoffLocationSpinner = findViewById(R.id.dropoffLocationSpinner);
        notesInput = findViewById(R.id.notesInput);
        proceedButton = findViewById(R.id.proceedButton);
        progressBar = findViewById(R.id.progressBar);
    }

    // Setup toolbar
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.create_booking);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // Get car data from intent
    private void loadCarInfo() {
        Intent intent = getIntent();
        carId = intent.getIntExtra("car_id", 0);
        carDailyPrice = intent.getDoubleExtra("car_price", 0);

        carNameValue = intent.getStringExtra("car_name");
        if (carNameValue == null) carNameValue = "";
        carName.setText(carNameValue);

        carImageUrl = intent.getStringExtra("car_image");
        if (carImageUrl == null) carImageUrl = "";

        // Just show placeholder (simple)
        carImage.setImageResource(R.drawable.car_placeholder);

        // Default dates
        pickupDate = Calendar.getInstance();
        dropoffDate = Calendar.getInstance();
        pickupDate.add(Calendar.DAY_OF_MONTH, 1);
        dropoffDate.add(Calendar.DAY_OF_MONTH, 2);

        updateDateTime();
        calculateTotal();
    }

    // Setup date and time pickers
    private void setupPickers() {
        pickupDateText.setOnClickListener(v -> showDatePicker(true));
        dropoffDateText.setOnClickListener(v -> showDatePicker(false));
        pickupTimeText.setOnClickListener(v -> showTimePicker(true));
        dropoffTimeText.setOnClickListener(v -> showTimePicker(false));
    }

    private void showDatePicker(boolean isPickup) {
        Calendar cal = isPickup ? pickupDate : dropoffDate;

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    cal.set(Calendar.YEAR, year);
                    cal.set(Calendar.MONTH, month);
                    cal.set(Calendar.DAY_OF_MONTH, day);

                    if (dropoffDate.before(pickupDate)) {
                        dropoffDate.setTime(pickupDate.getTime());
                        dropoffDate.add(Calendar.DAY_OF_MONTH, 1);
                    }

                    updateDateTime();
                    calculateTotal();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void showTimePicker(boolean isPickup) {
        Calendar cal = isPickup ? pickupTime : dropoffTime;

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    cal.set(Calendar.HOUR_OF_DAY, hour);
                    cal.set(Calendar.MINUTE, minute);
                    updateDateTime();
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    // Update date & time text (for UI)
    private void updateDateTime() {
        pickupDateText.setText(android.text.format.DateFormat.format("dd/MM/yyyy", pickupDate));
        dropoffDateText.setText(android.text.format.DateFormat.format("dd/MM/yyyy", dropoffDate));
        pickupTimeText.setText(android.text.format.DateFormat.format("HH:mm", pickupTime));
        dropoffTimeText.setText(android.text.format.DateFormat.format("HH:mm", dropoffTime));
    }

    // Calculate total price
    private void calculateTotal() {
        long diff = dropoffDate.getTimeInMillis() - pickupDate.getTimeInMillis();
        int days = (int) (diff / (1000L * 60 * 60 * 24)) + 1;
        if (days < 1) days = 1;

        daysCount = days;
        totalPriceValue = daysCount * carDailyPrice;

        totalDays.setText(daysCount + " days");
        totalPrice.setText(String.format("$%.2f", totalPriceValue));
    }

    // Load locations into spinner
    private void loadLocations() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_LOCATIONS,
                null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray array = response.getJSONArray("locations");
                            List<String> names = new ArrayList<>();

                            locations.clear();

                            for (int i = 0; i < array.length(); i++) {
                                JSONObject obj = array.getJSONObject(i);
                                Location loc = new Location(
                                        obj.getInt("id"),
                                        obj.getString("name"),
                                        obj.getString("address")
                                );
                                locations.add(loc);
                                names.add(loc.getName());
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_spinner_item,
                                    names
                            );
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                            pickupLocationSpinner.setAdapter(adapter);
                            dropoffLocationSpinner.setAdapter(adapter);

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show()
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Button listener
    private void setupListeners() {
        proceedButton.setOnClickListener(v -> createBooking());
    }

    // Create booking request then go to payment
    private void createBooking() {

        if (locations.isEmpty()) {
            Toast.makeText(this, "Please wait...", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        int pickupLocId = locations.get(pickupLocationSpinner.getSelectedItemPosition()).getId();
        int dropoffLocId = locations.get(dropoffLocationSpinner.getSelectedItemPosition()).getId();
        String notes = notesInput.getText().toString().trim();

        // IMPORTANT: format dates for server
        String pickupDateStr = android.text.format.DateFormat.format("yyyy-MM-dd", pickupDate).toString();
        String dropoffDateStr = android.text.format.DateFormat.format("yyyy-MM-dd", dropoffDate).toString();
        String pickupTimeStr = android.text.format.DateFormat.format("HH:mm", pickupTime).toString();
        String dropoffTimeStr = android.text.format.DateFormat.format("HH:mm", dropoffTime).toString();

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", sessionManager.getUserId());
            body.put("car_id", carId);
            body.put("pickup_location_id", pickupLocId);
            body.put("dropoff_location_id", dropoffLocId);

            // Required fields (server needs these)
            body.put("pickup_date", pickupDateStr);
            body.put("dropoff_date", dropoffDateStr);
            body.put("pickup_time", pickupTimeStr);
            body.put("dropoff_time", dropoffTimeStr);

            // Extra fields
            body.put("total_days", daysCount);
            body.put("total_price", totalPriceValue);
            body.put("notes", notes);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_CREATE_BOOKING,
                body,
                response -> {
                    showLoading(false);

                    boolean success = response.optBoolean("success", false);
                    if (!success) {
                        String msg = response.optString("message", "Server Error");
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        return;
                    }

                    int bookingId = response.optInt("booking_id", 0);

                    Intent i = new Intent(BookingActivity.this, PaymentActivity.class);
                    i.putExtra("booking_id", bookingId);
                    i.putExtra("car_id", carId);
                    i.putExtra("car_name", carNameValue);
                    i.putExtra("total_days", daysCount);
                    i.putExtra("total_price", totalPriceValue);
                    i.putExtra("car_image", carImageUrl);
                    startActivity(i);

                    finish();
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        proceedButton.setEnabled(!show);
    }
}