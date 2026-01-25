package com.example.carrentalcompany;

import android.content.Intent;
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
import com.example.carrentalcompany.adapters.CarAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.models.Car;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Manage Cars Activity
// View And Manage All Cars (Manager Only)
public class ManageCarsActivity extends AppCompatActivity
        implements CarAdapter.OnCarClickListener {

    // Toolbar
    private Toolbar toolbar;

    // RecyclerView Components
    private RecyclerView carsRecycler;
    private CarAdapter carAdapter;

    // Other UI Components
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;
    private FloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_manage_cars);

        // Initialize Views
        initViews();

        // Setup Toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Buttons And Refresh
        setupListeners();

        // Load Cars From Server
        loadCars();
    }

    @Override
    protected void onResume() {

        super.onResume();
        // Reload Cars When Returning To Screen
        loadCars();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        carsRecycler = findViewById(R.id.carsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
        fab = findViewById(R.id.fab);
    }

    // Setup Toolbar Title And Back Button
    private void setupToolbar() {

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar().setTitle("Manage Cars");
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

        carAdapter = new CarAdapter(this, this);
        carsRecycler.setLayoutManager(new LinearLayoutManager(this));
        carsRecycler.setAdapter(carAdapter);
    }

    // Setup Buttons And Swipe Refresh
    private void setupListeners() {

        // Swipe To Refresh Cars List
        swipeRefresh.setOnRefreshListener(
                new SwipeRefreshLayout.OnRefreshListener() {
                    @Override
                    public void onRefresh() {
                        loadCars();
                    }
                });

        // Add New Car Button
        fab.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                startActivity(
                        new Intent(
                                ManageCarsActivity.this,
                                AddEditCarActivity.class));
            }

        });
    }

    // Load Cars From API
    private void loadCars() {

        showLoading(true);

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        ApiHelper.URL_GET_CARS,
                        null,
                        new Response.Listener<JSONObject>() {

                            @Override
                            public void onResponse(JSONObject response) {

                                showLoading(false);

                                try {

                                    if (response.getBoolean("success")) {

                                        List<Car> cars =
                                                parseCars(
                                                        response.getJSONArray("cars"));

                                        if (cars.isEmpty()) {

                                            carAdapter.setCarList(new ArrayList<>());
                                            showEmptyView(true);
                                        }

                                        else {

                                            showEmptyView(false);
                                            carAdapter.setCarList(cars);
                                        }
                                    }

                                    else {

                                        carAdapter.setCarList(new ArrayList<>());
                                        showEmptyView(true);
                                    }

                                }

                                catch (JSONException e) {

                                    Toast.makeText(
                                            ManageCarsActivity.this,
                                            "Server Error",
                                            Toast.LENGTH_SHORT).show();

                                    carAdapter.setCarList(new ArrayList<>());
                                    showEmptyView(true);
                                }
                            }
                        },

                        new Response.ErrorListener() {

                            @Override
                            public void onErrorResponse(VolleyError error) {

                                showLoading(false);

                                Toast.makeText(
                                        ManageCarsActivity.this,
                                        "Network Error",
                                        Toast.LENGTH_LONG).show();

                                carAdapter.setCarList(new ArrayList<>());
                                showEmptyView(true);
                            }
                        });

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Convert JSON Array To List<Car>
    private List<Car> parseCars(JSONArray carsArray)
            throws JSONException {

        List<Car> cars = new ArrayList<>();

        for (int i = 0; i < carsArray.length(); i++) {

            JSONObject carJson =
                    carsArray.getJSONObject(i);

            Car car = new Car();

            car.setId(carJson.getInt("id"));
            car.setName(carJson.optString("name", ""));
            car.setTypeId(carJson.optInt("type_id", 0));
            car.setTypeName(carJson.optString("type_name", "Unknown"));
            car.setBrand(carJson.optString("brand", ""));
            car.setModel(carJson.optString("model", ""));
            car.setYear(carJson.optInt("year", 0));
            car.setColor(carJson.optString("color", ""));
            car.setLicensePlate(carJson.optString("license_plate", ""));
            car.setDailyPrice(carJson.optDouble("daily_price", 0));
            car.setImageUrl(carJson.optString("image_url", ""));
            car.setDescription(carJson.optString("description", ""));
            car.setSeats(carJson.optInt("seats", 5));
            car.setFuelType(carJson.optString("fuel_type", "petrol"));
            car.setTransmission(carJson.optString("transmission", "automatic"));
            car.setAvailable(carJson.optInt("is_available", 1) == 1);
            car.setFeatured(carJson.optInt("is_featured", 0) == 1);

            cars.add(car);
        }

        return cars;
    }

    // Show Or Hide Loading
    private void showLoading(boolean show) {

        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // Show Or Hide Empty View
    private void showEmptyView(boolean show) {

        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        carsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // Handle Car Item Click
    @Override
    public void onCarClick(Car car) {

        Intent intent =
                new Intent(
                        ManageCarsActivity.this,
                        AddEditCarActivity.class);

        intent.putExtra("car_id", car.getId());
        intent.putExtra("car_name", car.getName());
        intent.putExtra("car_type_id", car.getTypeId());
        intent.putExtra("car_brand", car.getBrand());
        intent.putExtra("car_model", car.getModel());
        intent.putExtra("car_year", car.getYear());
        intent.putExtra("car_color", car.getColor());
        intent.putExtra("car_license", car.getLicensePlate());
        intent.putExtra("car_price", car.getDailyPrice());
        intent.putExtra("car_seats", car.getSeats());
        intent.putExtra("car_fuel", car.getFuelType());
        intent.putExtra("car_transmission", car.getTransmission());
        intent.putExtra("car_description", car.getDescription());
        intent.putExtra("car_image", car.getImageUrl());
        intent.putExtra("car_available", car.isAvailable());
        intent.putExtra("car_featured", car.isFeatured());

        startActivity(intent);
    }
}
