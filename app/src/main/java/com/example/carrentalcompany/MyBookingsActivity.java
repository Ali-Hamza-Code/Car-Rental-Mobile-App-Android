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
import com.android.volley.Response;
import com.android.volley.VolleyError;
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

// My Bookings Activity
// Shows All User Bookings
public class MyBookingsActivity extends AppCompatActivity {

    // Toolbar
    private Toolbar toolbar;

    // RecyclerView Components
    private RecyclerView bookingsRecycler;
    private BookingAdapter bookingAdapter;

    // Other UI Components
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_my_bookings);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Initialize Views
        initViews();

        // Setup Toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Swipe Refresh
        setupListeners();

        // Load Bookings From Server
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

            getSupportActionBar().setTitle("My Bookings");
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

        bookingAdapter = new BookingAdapter(this);
        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecycler.setAdapter(bookingAdapter);
    }

    // Setup Swipe To Refresh
    private void setupListeners() {

        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                loadBookings();
            }

        });

    }

    // Load Bookings From API
    private void loadBookings() {

        showLoading(true);

        String url = ApiHelper.URL_GET_BOOKINGS + "?user_id=" + sessionManager.getUserId();

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        showLoading(false);

                        try {

                            if (response.getBoolean("success")) {

                                List<Booking> bookings = parseBookings(response.getJSONArray("bookings"));

                                if (bookings.isEmpty()) {

                                    bookingAdapter.setBookings(new ArrayList<>());
                                    showEmptyView(true);
                                }

                                else {

                                    showEmptyView(false);
                                    bookingAdapter.setBookings(bookings);
                                }

                            }

                            else {

                                bookingAdapter.setBookings(new ArrayList<>());
                                showEmptyView(true);
                            }

                        }

                        catch (JSONException e) {

                            Toast.makeText(MyBookingsActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                            bookingAdapter.setBookings(new ArrayList<>());
                            showEmptyView(true);
                        }

                    }

                },

                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        showLoading(false);
                        Toast.makeText(MyBookingsActivity.this, "Network Error", Toast.LENGTH_LONG).show();
                        bookingAdapter.setBookings(new ArrayList<>());
                        showEmptyView(true);
                    }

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

    // Show Or Hide Loading Indicator
    private void showLoading(boolean show) {

        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // Show Or Hide Empty View
    private void showEmptyView(boolean show) {

        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        bookingsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}