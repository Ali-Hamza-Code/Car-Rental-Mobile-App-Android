package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.adapters.BookingAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.example.carrentalcompany.models.Booking;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * My Bookings Activity - View user's booking history
 */
public class MyBookingsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView bookingsRecycler;
    private BookingAdapter bookingAdapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadBookings();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        bookingsRecycler = findViewById(R.id.bookingsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.my_bookings);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        bookingAdapter = new BookingAdapter(this);
        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecycler.setAdapter(bookingAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadBookings);
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);
    }

    private void loadBookings() {
        showLoading(true);

        String url = ApiHelper.URL_GET_BOOKINGS + "?user_id=" + sessionManager.getUserId();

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
}
