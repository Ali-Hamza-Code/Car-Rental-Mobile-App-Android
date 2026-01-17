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

/**
 * Manage Cars Activity - View and manage all cars (Manager only)
 */
public class ManageCarsActivity extends AppCompatActivity implements CarAdapter.OnCarClickListener {

    private Toolbar toolbar;
    private RecyclerView carsRecycler;
    private CarAdapter carAdapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;
    private FloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_cars);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadCars();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCars();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        carsRecycler = findViewById(R.id.carsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
        fab = findViewById(R.id.fab);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.manage_cars);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        carAdapter = new CarAdapter(this, this);
        carsRecycler.setLayoutManager(new LinearLayoutManager(this));
        carsRecycler.setAdapter(carAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadCars);
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);

        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditCarActivity.class)));
    }

    private void loadCars() {
        showLoading(true);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_CARS,
                null,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            List<Car> cars = parseCars(response.getJSONArray("cars"));
                            if (cars.isEmpty()) {
                                showEmptyView(true);
                            } else {
                                showEmptyView(false);
                                carAdapter.setCarList(cars);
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

    private List<Car> parseCars(JSONArray carsArray) throws JSONException {
        List<Car> cars = new ArrayList<>();
        for (int i = 0; i < carsArray.length(); i++) {
            JSONObject carJson = carsArray.getJSONObject(i);
            Car car = new Car();
            car.setId(carJson.getInt("id"));
            car.setName(carJson.getString("name"));
            car.setTypeId(carJson.optInt("type_id", 0));
            car.setTypeName(carJson.optString("type_name", ""));
            car.setBrand(carJson.getString("brand"));
            car.setModel(carJson.getString("model"));
            car.setYear(carJson.getInt("year"));
            car.setColor(carJson.optString("color", ""));
            car.setLicensePlate(carJson.getString("license_plate"));
            car.setDailyPrice(carJson.getDouble("daily_price"));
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

    private void showLoading(boolean show) {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmptyView(boolean show) {
        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        carsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onCarClick(Car car) {
        Intent intent = new Intent(this, AddEditCarActivity.class);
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
