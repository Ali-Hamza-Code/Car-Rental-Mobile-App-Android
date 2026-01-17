package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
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
 * All Bookings Activity - View and manage all bookings (Manager only)
 */
public class AllBookingsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {

    private Toolbar toolbar;
    private Spinner statusSpinner;
    private RecyclerView bookingsRecycler;
    private BookingAdapter bookingAdapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    private String selectedStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_bookings);

        initViews();
        setupToolbar();
        setupSpinner();
        setupRecyclerView();
        setupListeners();
        loadBookings();
    }

    private void initViews() {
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
        String[] statuses = { "All", "Pending", "Confirmed", "In Progress", "Completed", "Cancelled" };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(adapter);

        statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 1:
                        selectedStatus = "pending";
                        break;
                    case 2:
                        selectedStatus = "confirmed";
                        break;
                    case 3:
                        selectedStatus = "in_progress";
                        break;
                    case 4:
                        selectedStatus = "completed";
                        break;
                    case 5:
                        selectedStatus = "cancelled";
                        break;
                    default:
                        selectedStatus = "";
                }
                loadBookings();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupRecyclerView() {
        bookingAdapter = new BookingAdapter(this, this);
        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecycler.setAdapter(bookingAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadBookings);
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);
    }

    private void loadBookings() {
        showLoading(true);

        String url = ApiHelper.URL_GET_BOOKINGS;
        if (!selectedStatus.isEmpty()) {
            url += "?status=" + selectedStatus;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            List<Booking> bookings = parseBookings(response.getJSONArray("bookings"));
                            if (bookings.isEmpty()) {
                                showEmptyView(true);
                            } else {
                                showEmptyView(false);
                                bookingAdapter.setBookings(bookings);
                            }
                        } else {
                            showEmptyView(true);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                        showEmptyView(true);
                    }
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                    showEmptyView(true);
                });

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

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

    private void showLoading(boolean show) {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmptyView(boolean show) {
        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        bookingsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onBookingClick(Booking booking) {
        showStatusChangeDialog(booking);
    }

    private void showStatusChangeDialog(Booking booking) {
        String[] statuses = { "pending", "confirmed", "in_progress", "completed", "cancelled" };
        String[] displayStatuses = { "Pending", "Confirmed", "In Progress", "Completed", "Cancelled" };

        int currentIndex = 0;
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(booking.getStatus())) {
                currentIndex = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Update Booking Status")
                .setSingleChoiceItems(displayStatuses, currentIndex, (dialog, which) -> {
                    updateBookingStatus(booking.getId(), statuses[which]);
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void updateBookingStatus(int bookingId, String newStatus) {
        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("id", bookingId);
            requestBody.put("status", newStatus);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_UPDATE_BOOKING,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Status updated", Toast.LENGTH_SHORT).show();
                            loadBookings();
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
}
