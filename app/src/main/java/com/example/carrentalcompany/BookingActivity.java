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
import com.bumptech.glide.Glide;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.example.carrentalcompany.models.Location;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Booking Activity - Create a new car booking with dates and locations
 */
public class BookingActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private ImageView carImage;
    private TextView carName, totalDays, totalPrice;
    private TextView pickupDateText, pickupTimeText, dropoffDateText, dropoffTimeText;
    private Spinner pickupLocationSpinner, dropoffLocationSpinner;
    private EditText notesInput;
    private Button proceedButton;
    private ProgressBar progressBar;

    private SessionManager sessionManager;
    private List<Location> locations = new ArrayList<>();

    private int carId;
    private double carDailyPrice;

    private Calendar pickupDate = Calendar.getInstance();
    private Calendar pickupTime = Calendar.getInstance();
    private Calendar dropoffDate = Calendar.getInstance();
    private Calendar dropoffTime = Calendar.getInstance();

    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
    private SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
    private SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private SimpleDateFormat apiTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadCarInfo();
        setupDateTimePickers();
        loadLocations();
        setupListeners();
    }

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

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.create_booking);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadCarInfo() {
        Intent intent = getIntent();
        carId = intent.getIntExtra("car_id", 0);
        carDailyPrice = intent.getDoubleExtra("car_price", 0);

        carName.setText(intent.getStringExtra("car_name"));

        String imageUrl = intent.getStringExtra("car_image");
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_car_placeholder)
                    .into(carImage);
        }

        // Set default dates (tomorrow for pickup, day after for dropoff)
        pickupDate.add(Calendar.DAY_OF_MONTH, 1);
        dropoffDate.add(Calendar.DAY_OF_MONTH, 2);

        updateDateTimeDisplay();
        calculateTotal();
    }

    private void setupDateTimePickers() {
        pickupDateText.setOnClickListener(v -> showDatePicker(true));
        dropoffDateText.setOnClickListener(v -> showDatePicker(false));
        pickupTimeText.setOnClickListener(v -> showTimePicker(true));
        dropoffTimeText.setOnClickListener(v -> showTimePicker(false));
    }

    private void showDatePicker(boolean isPickup) {
        Calendar cal = isPickup ? pickupDate : dropoffDate;
        Calendar minDate = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            cal.set(year, month, day);
            if (isPickup) {
                // Ensure dropoff is after pickup
                if (dropoffDate.before(pickupDate)) {
                    dropoffDate.setTimeInMillis(pickupDate.getTimeInMillis());
                    dropoffDate.add(Calendar.DAY_OF_MONTH, 1);
                }
            }
            updateDateTimeDisplay();
            calculateTotal();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        dialog.show();
    }

    private void showTimePicker(boolean isPickup) {
        Calendar cal = isPickup ? pickupTime : dropoffTime;

        TimePickerDialog dialog = new TimePickerDialog(this, (view, hour, minute) -> {
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            updateDateTimeDisplay();
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false);

        dialog.show();
    }

    private void updateDateTimeDisplay() {
        pickupDateText.setText(dateFormat.format(pickupDate.getTime()));
        pickupTimeText.setText(timeFormat.format(pickupTime.getTime()));
        dropoffDateText.setText(dateFormat.format(dropoffDate.getTime()));
        dropoffTimeText.setText(timeFormat.format(dropoffTime.getTime()));
    }

    private void calculateTotal() {
        long diffMillis = dropoffDate.getTimeInMillis() - pickupDate.getTimeInMillis();
        int days = (int) Math.max(1, TimeUnit.MILLISECONDS.toDays(diffMillis) + 1);
        double total = days * carDailyPrice;

        totalDays.setText(String.format("%d %s", days, days == 1 ? "day" : "days"));
        totalPrice.setText(String.format("$%.2f", total));
    }

    private void loadLocations() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_LOCATIONS,
                null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray locationsArray = response.getJSONArray("locations");
                            locations.clear();

                            List<String> locationNames = new ArrayList<>();

                            for (int i = 0; i < locationsArray.length(); i++) {
                                JSONObject locJson = locationsArray.getJSONObject(i);
                                Location loc = new Location(
                                        locJson.getInt("id"),
                                        locJson.getString("name"),
                                        locJson.getString("address"));
                                locations.add(loc);
                                locationNames.add(loc.getName());
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_spinner_item,
                                    locationNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            pickupLocationSpinner.setAdapter(adapter);
                            dropoffLocationSpinner.setAdapter(adapter);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show());

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void setupListeners() {
        proceedButton.setOnClickListener(v -> createBooking());
    }

    private void createBooking() {
        if (locations.isEmpty()) {
            Toast.makeText(this, "Please wait for locations to load", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        int pickupLocId = locations.get(pickupLocationSpinner.getSelectedItemPosition()).getId();
        int dropoffLocId = locations.get(dropoffLocationSpinner.getSelectedItemPosition()).getId();

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("user_id", sessionManager.getUserId());
            requestBody.put("car_id", carId);
            requestBody.put("pickup_location_id", pickupLocId);
            requestBody.put("dropoff_location_id", dropoffLocId);
            requestBody.put("pickup_date", apiDateFormat.format(pickupDate.getTime()));
            requestBody.put("pickup_time", apiTimeFormat.format(pickupTime.getTime()));
            requestBody.put("dropoff_date", apiDateFormat.format(dropoffDate.getTime()));
            requestBody.put("dropoff_time", apiTimeFormat.format(dropoffTime.getTime()));
            requestBody.put("notes", notesInput.getText().toString().trim());
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_CREATE_BOOKING,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            int bookingId = response.getInt("booking_id");
                            double totalPriceVal = response.getDouble("total_price");

                            // Go to payment
                            Intent intent = new Intent(this, PaymentActivity.class);
                            intent.putExtra("booking_id", bookingId);
                            intent.putExtra("total_price", totalPriceVal);
                            intent.putExtra("car_name", carName.getText().toString());
                            startActivity(intent);
                            finish();
                        } else {
                            String message = response.optString("message", getString(R.string.error_server));
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        proceedButton.setEnabled(!show);
    }
}
