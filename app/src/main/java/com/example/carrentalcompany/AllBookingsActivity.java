package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.adapters.BookingAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.models.Booking;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * All Bookings Activity (Manager)
 * - View bookings
 * - Filter by status (Spinner)
 * - Update booking status (Dialog)
 */
public class AllBookingsActivity extends AppCompatActivity
        implements BookingAdapter.OnBookingClickListener {

    // UI
    private Toolbar toolbar;
    private Spinner statusSpinner;
    private RecyclerView bookingsRecycler;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    // Adapter
    private BookingAdapter bookingAdapter;

    // Filter
    private String selectedStatus = ""; // empty => all

    // Spinner mapping
    private static final String[] SPINNER_LABELS =
            {"All", "Pending", "Confirmed", "In Progress", "Completed", "Cancelled"};

    // Index 0 => "", 1 => "pending", ... (same order as SPINNER_LABELS)
    private static final String[] STATUS_VALUES =
            {"", "pending", "confirmed", "in_progress", "completed", "cancelled"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_bookings);

        bindViews();
        setupToolbar();
        setupSpinner();
        setupRecycler();
        setupSwipeRefresh();

        loadBookings(); // initial load
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);
        statusSpinner = findViewById(R.id.statusSpinner);
        bookingsRecycler = findViewById(R.id.bookingsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.all_bookings);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, SPINNER_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(adapter);

        // When user selects a status -> reload with filter
        statusSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedStatus = STATUS_VALUES[position]; // mapping by index
                loadBookings();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // do nothing
            }
        });
    }

    private void setupRecycler() {
        bookingAdapter = new BookingAdapter(this, this);
        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecycler.setAdapter(bookingAdapter);
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(this::loadBookings);
        swipeRefresh.setColorSchemeResources(R.color.blue, R.color.orange);
    }

    // ------------------ Load Bookings ------------------

    private void loadBookings() {
        showLoading(true);

        String url = buildBookingsUrl();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    showLoading(false);
                    handleBookingsResponse(response);
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                    showEmpty(true);
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    /**
     * Build URL based on selectedStatus (empty => all).
     */
    private String buildBookingsUrl() {
        if (selectedStatus.isEmpty()) return ApiHelper.URL_GET_BOOKINGS;
        return ApiHelper.URL_GET_BOOKINGS + "?status=" + selectedStatus;
    }

    private void handleBookingsResponse(JSONObject response) {
        try {
            if (!response.getBoolean("success")) {
                showEmpty(true);
                return;
            }

            List<Booking> list = parseBookings(response.getJSONArray("bookings"));

            if (list.isEmpty()) {
                showEmpty(true);
            } else {
                showEmpty(false);
                bookingAdapter.setBookings(list);
            }

        } catch (JSONException e) {
            Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
            showEmpty(true);
        }
    }

    /**
     * Convert JSON array -> List<Booking>
     */
    private List<Booking> parseBookings(JSONArray bookingsArray) throws JSONException {
        List<Booking> bookings = new ArrayList<>();

        for (int i = 0; i < bookingsArray.length(); i++) {
            JSONObject json = bookingsArray.getJSONObject(i);

            Booking b = new Booking();
            b.setId(json.getInt("id"));
            b.setUserId(json.getInt("user_id"));
            b.setUserName(json.optString("user_name", ""));

            b.setCarId(json.getInt("car_id"));
            b.setCarName(json.optString("car_name", ""));
            b.setCarBrand(json.optString("brand", ""));
            b.setCarModel(json.optString("model", ""));
            b.setCarImageUrl(json.optString("image_url", ""));

            b.setPickupDate(json.getString("pickup_date"));
            b.setDropoffDate(json.getString("dropoff_date"));
            b.setPickupLocationName(json.optString("pickup_location_name", ""));
            b.setDropoffLocationName(json.optString("dropoff_location_name", ""));

            b.setTotalDays(json.getInt("total_days"));
            b.setTotalPrice(json.getDouble("total_price"));

            b.setStatus(json.getString("status"));
            b.setPaymentStatus(json.getString("payment_status"));
            b.setCreatedAt(json.getString("created_at"));

            bookings.add(b);
        }
        return bookings;
    }

    // ------------------ UI Helpers ------------------

    private void showLoading(boolean show) {

        swipeRefresh.setRefreshing(false); // stop swipe animation
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmpty(boolean show) {

        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        bookingsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // ------------------ Booking Click (Update Status) ------------------

    @Override
    public void onBookingClick(Booking booking) {
        showStatusDialog(booking);
    }

    private void showStatusDialog(Booking booking) {
        // Values for API + values for display
        String[] statuses = {"pending", "confirmed", "in_progress", "completed", "cancelled"};
        String[] display = {"Pending", "Confirmed", "In Progress", "Completed", "Cancelled"};

        // Find current status index
        int currentIndex = 0;

        for (int i = 0; i < statuses.length; i++) {

            if (statuses[i].equalsIgnoreCase(booking.getStatus())) {

                currentIndex = i;
                break;
            }

        }

        new AlertDialog.Builder(this)
                .setTitle("Update Booking Status")
                .setSingleChoiceItems(display, currentIndex, (dialog, which) -> {
                    dialog.dismiss();
                    updateBookingStatus(booking.getId(), statuses[which]);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void updateBookingStatus(int bookingId, String newStatus) {
        showLoading(true);

        JSONObject body = new JSONObject();
        try {
            body.put("id", bookingId);
            body.put("status", newStatus);
        } catch (JSONException e) {
            showLoading(false);
            Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_UPDATE_BOOKING,
                body,
                response -> {
                    showLoading(false);
                    handleUpdateStatusResponse(response);
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void handleUpdateStatusResponse(JSONObject response) {
        try {
            if (response.getBoolean("success")) {
                Toast.makeText(this, "Status updated", Toast.LENGTH_SHORT).show();
                loadBookings(); // reload list after update
            } else {
                String msg = response.optString("message", getString(R.string.error_server));
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        } catch (JSONException e) {
            Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
        }
    }
}