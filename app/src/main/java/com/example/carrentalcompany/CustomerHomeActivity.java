package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.adapters.CarAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.example.carrentalcompany.models.Car;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

// Customer Home Activity
// Main Screen For Customer
public class CustomerHomeActivity extends AppCompatActivity implements CarAdapter.OnCarClickListener {

    // Header Views
    private TextView welcomeText;
    private TextView walletBalance;

    // RecyclerView Components
    private RecyclerView featuredCarsRecycler;
    private CarAdapter carAdapter;

    // Other UI Components
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate Method
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_customer_home);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Initialize Views
        initViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Click Listeners
        setupListeners();

        // Show User Info
        updateUserInfo();

        // Load Cars From Server
        loadFeaturedCars();
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Refresh User Info When Returning To Screen
        updateUserInfo();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        welcomeText = findViewById(R.id.welcomeText);
        walletBalance = findViewById(R.id.walletBalance);
        featuredCarsRecycler = findViewById(R.id.featuredCarsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    // Setup RecyclerView And Adapter
    private void setupRecyclerView() {

        featuredCarsRecycler.setLayoutManager(new LinearLayoutManager(this));
        carAdapter = new CarAdapter(this, this);
        featuredCarsRecycler.setAdapter(carAdapter);
    }

    // Setup Buttons And Swipe Refresh
    private void setupListeners() {

        // Swipe To Refresh
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                loadFeaturedCars();
            }
        });

        // Browse Cars Button
        findViewById(R.id.browseCarsBtn).setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                startActivity(new Intent(CustomerHomeActivity.this, BrowseCarsActivity.class));
            }
        });

        // My Bookings Button
        findViewById(R.id.myBookingsBtn).setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                startActivity(new Intent(CustomerHomeActivity.this, MyBookingsActivity.class));
            }
        });

        // Wallet Button
        findViewById(R.id.walletBtn).setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                startActivity(new Intent(CustomerHomeActivity.this, WalletActivity.class));
            }
        });

        // Profile Button
        findViewById(R.id.profileBtn).setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                startActivity(new Intent(CustomerHomeActivity.this, ProfileActivity.class));
            }
        });

        // Logout Button
        findViewById(R.id.logoutBtn).setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                showLogoutDialog();
            }
        });
    }

    // Show User Name And Wallet Balance
    private void updateUserInfo() {

        welcomeText.setText("Hello, " + sessionManager.getFullName());
        walletBalance.setText("$" + sessionManager.getWalletBalance());
    }

    // Load Featured Cars From API
    private void loadFeaturedCars() {

        showLoading(true);

        String url = ApiHelper.URL_GET_CARS + "?featured=true";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        showLoading(false);

                        try {

                            if (response.getBoolean("success")) {

                                List<Car> cars = parseCars(response.getJSONArray("cars"));

                                updateUI(cars);
                            }

                            else {

                                showEmptyView(true);
                            }

                        }

                        catch (JSONException e) {

                            Toast.makeText(CustomerHomeActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                            showEmptyView(true);
                        }

                    }

                },

                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        showLoading(false);
                        Toast.makeText(CustomerHomeActivity.this, "Network Error", Toast.LENGTH_LONG).show();showEmptyView(true);
                    }

                }

        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Convert JSON Array To List<Car>
    private List<Car> parseCars(JSONArray carsArray) throws JSONException {

        List<Car> cars = new ArrayList<>();

        for (int i = 0; i < carsArray.length(); i++) {

            JSONObject carJson = carsArray.getJSONObject(i);

            Car car = new Car();

            // Basic Info
            car.setId(carJson.getInt("id"));
            car.setName(carJson.getString("name"));
            car.setBrand(carJson.optString("brand", ""));
            car.setModel(carJson.optString("model", ""));
            car.setDailyPrice(carJson.getDouble("daily_price"));
            car.setImageUrl(carJson.optString("image_url", ""));

            // Type Name
            car.setTypeName(carJson.optString("type_name", "Car"));

            // Seats
            car.setSeats(carJson.optInt("seats", 4));

            // Transmission
            car.setTransmission(carJson.optString("transmission", "Automatic"));

            // Fuel Type
            car.setFuelType(carJson.optString("fuel_type", "Petrol"));

            // Availability
            car.setAvailable(carJson.optInt("is_available", 1) == 1);

            // Featured
            car.setFeatured(carJson.optInt("is_featured", 0) == 1);

            cars.add(car);
        }

        return cars;
    }

    // Update UI Based On Car List
    private void updateUI(List<Car> cars) {

        if (cars.isEmpty()) {

            showEmptyView(true);
        }

        else {

            showEmptyView(false);
            carAdapter.setCarList(cars);
        }

    }

    // Show Or Hide Loading
    private void showLoading(boolean show) {

        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // Show Or Hide Empty View
    private void showEmptyView(boolean show) {

        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        featuredCarsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // Logout Confirmation Dialog
    private void showLogoutDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");

        builder.setPositiveButton("Logout",
                (dialog, which) -> {

                    sessionManager.logout();

                    Intent intent = new Intent(CustomerHomeActivity.this, MainActivity.class);

                    startActivity(intent);
                    finish();
                });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // Handle Car Item Click
    @Override
    public void onCarClick(Car car) {

        Intent intent = new Intent(CustomerHomeActivity.this, CarDetailActivity.class);

        intent.putExtra("car_id", car.getId());
        startActivity(intent);
    }

}