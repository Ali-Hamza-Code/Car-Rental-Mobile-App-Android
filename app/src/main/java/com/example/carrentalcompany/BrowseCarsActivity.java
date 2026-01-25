package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.example.carrentalcompany.models.CarType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Browse Cars Activity
// Show All Cars With Filter By Type
public class BrowseCarsActivity extends AppCompatActivity implements CarAdapter.OnCarClickListener {

    // UI Components
    private Toolbar toolbar;
    private Spinner typeSpinner;
    private RecyclerView carsRecycler;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    // RecyclerView Adapter
    private CarAdapter carAdapter;

    // Data
    private List<CarType> carTypes = new ArrayList<>();
    private int selectedTypeId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_browse_cars);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadCarTypes();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        typeSpinner = findViewById(R.id.typeSpinner);
        carsRecycler = findViewById(R.id.carsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    // Setup Toolbar
    private void setupToolbar() {

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Browse Cars");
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

        carsRecycler.setLayoutManager(new LinearLayoutManager(this));
        carAdapter = new CarAdapter(this, this);
        carsRecycler.setAdapter(carAdapter);
    }

    // Setup Spinner And Swipe Refresh
    private void setupListeners() {

        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadCars();
            }
        });

        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                if (position == 0) {
                    selectedTypeId = 0;
                } else {
                    selectedTypeId = carTypes.get(position - 1).getId();
                }

                loadCars();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    // Load Car Types For Spinner
    private void loadCarTypes() {

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_CAR_TYPES,
                null,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        try {

                            if (response.getBoolean("success")) {

                                JSONArray typesArray = response.getJSONArray("types");

                                carTypes.clear();

                                List<String> typeNames = new ArrayList<>();
                                typeNames.add("All Types");

                                for (int i = 0; i < typesArray.length(); i++) {

                                    JSONObject typeJson = typesArray.getJSONObject(i);

                                    CarType type = new CarType(
                                            typeJson.getInt("id"),
                                            typeJson.getString("name"),
                                            typeJson.optString("description", "")
                                    );

                                    carTypes.add(type);
                                    typeNames.add(type.getName());
                                }

                                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                        BrowseCarsActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        typeNames
                                );

                                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                typeSpinner.setAdapter(adapter);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        loadCars();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        loadCars();
                    }
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Load Cars From API
    private void loadCars() {

        showLoading(true);

        String url = ApiHelper.URL_GET_CARS;

        if (selectedTypeId > 0) {
            url += "?type_id=" + selectedTypeId;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        showLoading(false);

                        try {

                            if (response.getBoolean("success")) {

                                List<Car> cars = parseCars(response.getJSONArray("cars"));
                                updateUI(cars);

                            } else {

                                showEmptyView(true);
                            }

                        } catch (JSONException e) {

                            Toast.makeText(BrowseCarsActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                            showEmptyView(true);
                        }
                    }
                },
                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        showLoading(false);
                        Toast.makeText(BrowseCarsActivity.this, "Network Error", Toast.LENGTH_LONG).show();
                        showEmptyView(true);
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

            car.setId(carJson.getInt("id"));
            car.setName(carJson.optString("name", ""));
            car.setTypeId(carJson.optInt("type_id", 0));
            car.setTypeName(carJson.optString("type_name", "Car"));
            car.setBrand(carJson.optString("brand", ""));
            car.setModel(carJson.optString("model", ""));
            car.setYear(carJson.optInt("year", 0));
            car.setColor(carJson.optString("color", ""));
            car.setDailyPrice(carJson.optDouble("daily_price", 0));
            car.setImageUrl(carJson.optString("image_url", ""));
            car.setDescription(carJson.optString("description", ""));
            car.setSeats(carJson.optInt("seats", 4));
            car.setFuelType(carJson.optString("fuel_type", ""));
            car.setTransmission(carJson.optString("transmission", ""));
            car.setAvailable(carJson.optInt("is_available", 1) == 1);
            car.setFeatured(carJson.optInt("is_featured", 0) == 1);

            cars.add(car);
        }

        return cars;
    }

    // Update UI Based On Car List
    private void updateUI(List<Car> cars) {

        if (cars.isEmpty()) {
            showEmptyView(true);
        } else {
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
        carsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    // Handle Car Item Click
    @Override
    public void onCarClick(Car car) {

        Intent intent = new Intent(BrowseCarsActivity.this, CarDetailActivity.class);

        // Send full car details so CarDetailActivity can display everything
        intent.putExtra("car_id", car.getId());
        intent.putExtra("car_name", car.getName());
        intent.putExtra("car_type", car.getTypeName());
        intent.putExtra("car_price", car.getDailyPrice());
        intent.putExtra("car_description", car.getDescription());
        intent.putExtra("car_brand", car.getBrand());
        intent.putExtra("car_model", car.getModel());
        intent.putExtra("car_year", car.getYear());
        intent.putExtra("car_color", car.getColor());
        intent.putExtra("car_seats", car.getSeats());
        intent.putExtra("car_fuel", car.getFuelType());
        intent.putExtra("car_transmission", car.getTransmission());
        intent.putExtra("car_available", car.isAvailable());
        intent.putExtra("car_image", car.getImageUrl());

        startActivity(intent);
    }
}