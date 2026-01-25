package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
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

// Assigned Bookings Activity
// Shows Active Bookings Assigned For Employee
public class AssignedBookingsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {

    // Toolbar
    private Toolbar toolbar;

    // RecyclerView Components
    private RecyclerView bookingsRecycler;
    private BookingAdapter bookingAdapter;

    // Swipe Refresh
    private SwipeRefreshLayout swipeRefresh;

    // Progress And Empty View
    private ProgressBar progressBar;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_assigned_bookings);

        // Initialize Views
        initViews();

        // Setup Toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Swipe Refresh Listener
        setupListeners();

        // Load Assigned Bookings
        loadBookings();
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Reload Bookings When Returning To Screen
        loadBookings();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        bookingsRecycler = findViewById(R.id.bookingsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    // Setup Toolbar Title And Back Button
    private void setupToolbar() {

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar().setTitle("Assigned Bookings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                finish();
            }

        });

    }

    // Setup RecyclerView And Adapter
    private void setupRecyclerView() {

        bookingAdapter = new BookingAdapter(this, this);
        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecycler.setAdapter(bookingAdapter);
    }

    // Setup Swipe Refresh Listener
    private void setupListeners() {

        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                loadBookings();
            }
        });
    }

    // Load Active Bookings From Server
    private void loadBookings() {

        showLoading(true);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, ApiHelper.URL_GET_BOOKINGS, null,

                response -> {

                    showLoading(false);

                    try {

                        if (response.getBoolean("success")) {

                            List<Booking> bookings = parseBookings(response.getJSONArray("bookings"));

                            // Filter Active Bookings Only
                            List<Booking> activeBookings = new ArrayList<>();

                            for (Booking booking : bookings) {

                                String status = booking.getStatus();

                                if (status.equals("pending") || status.equals("confirmed") || status.equals("in_progress")) {

                                    activeBookings.add(booking);
                                }

                            }

                            if (activeBookings.isEmpty()) {

                                bookingAdapter.setBookings(new ArrayList<>());
                                showEmptyView(true);
                            }

                            else {

                                showEmptyView(false);
                                bookingAdapter.setBookings(activeBookings);
                            }

                        }

                        else {

                            bookingAdapter.setBookings(new ArrayList<>());
                            showEmptyView(true);
                        }

                    }

                    catch (JSONException e) {

                        Toast.makeText(AssignedBookingsActivity.this, "Server Error", Toast.LENGTH_SHORT).show();

                        bookingAdapter.setBookings(new ArrayList<>());
                        showEmptyView(true);
                    }

                },

                error -> {

                    showLoading(false);

                    Toast.makeText(AssignedBookingsActivity.this, "Network Error", Toast.LENGTH_LONG).show();

                    bookingAdapter.setBookings(new ArrayList<>());
                    showEmptyView(true);
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Convert JSON Array To List<Booking>
    private List<Booking> parseBookings(JSONArray bookingsArray) throws JSONException {

        List<Booking> bookings = new ArrayList<>();

        for (int i = 0; i < bookingsArray.length(); i++) {

            JSONObject json = bookingsArray.getJSONObject(i);

            Booking booking = new Booking();

            booking.setId(json.getInt("id"));
            booking.setUserId(json.getInt("user_id"));
            booking.setUserName(json.optString("user_name", ""));
            booking.setCarId(json.getInt("car_id"));
            booking.setCarName(json.optString("car_name", ""));
            booking.setCarBrand(json.optString("brand", ""));
            booking.setCarModel(json.optString("model", ""));
            booking.setCarImageUrl(json.optString("image_url", ""));
            booking.setPickupDate(json.getString("pickup_date"));
            booking.setDropoffDate(json.getString("dropoff_date"));
            booking.setPickupLocationName(json.optString("pickup_location_name", ""));
            booking.setDropoffLocationName(json.optString("dropoff_location_name", ""));
            booking.setTotalDays(json.getInt("total_days"));
            booking.setTotalPrice(json.getDouble("total_price"));
            booking.setStatus(json.getString("status"));
            booking.setPaymentStatus(json.getString("payment_status"));
            booking.setCreatedAt(json.getString("created_at"));

            bookings.add(booking);
        }

        return bookings;
    }

    // Show Or Hide Loading
    private void showLoading(boolean show) {

        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // Show Or Hide Empty View
    private void showEmptyView(boolean show) {

        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        bookingsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // Handle Booking Item Click
    @Override
    public void onBookingClick(Booking booking) {

        showStatusChangeDialog(booking);
    }

    // Show Dialog To Update Booking Status
    private void showStatusChangeDialog(Booking booking) {

        String[] statuses = { "confirmed", "in_progress", "completed" };

        String[] displayStatuses = { "Confirm Booking", "Start Rental", "Complete Rental" };

        new AlertDialog.Builder(this).setTitle("Update Booking Status").setItems(displayStatuses, (dialog, which) -> {

            updateBookingStatus(booking.getId(), statuses[which]);}).setNegativeButton("Cancel", null).show();
    }

    // Update Booking Status On Server
    private void updateBookingStatus(int bookingId, String newStatus) {

        showLoading(true);

        JSONObject requestBody = new JSONObject();

        try {

            requestBody.put("id", bookingId);
            requestBody.put("status", newStatus);
        }

        catch (JSONException e) {

            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ApiHelper.URL_UPDATE_BOOKING, requestBody,

                response -> {

                    showLoading(false);

                    try {

                        if (response.getBoolean("success")) {

                            Toast.makeText(AssignedBookingsActivity.this, "Status Updated", Toast.LENGTH_SHORT).show();

                            loadBookings();
                        }

                        else {

                            Toast.makeText(AssignedBookingsActivity.this, "Update Failed", Toast.LENGTH_LONG).show();
                        }

                    }

                    catch (JSONException e) {

                        Toast.makeText(AssignedBookingsActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                    }

                },

                error -> {

                    showLoading(false);

                    Toast.makeText(AssignedBookingsActivity.this, "Network Error", Toast.LENGTH_LONG).show();
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);

    }

}