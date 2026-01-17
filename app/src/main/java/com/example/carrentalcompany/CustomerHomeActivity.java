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
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.adapters.CarAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.example.carrentalcompany.models.Car;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Customer Home Activity - Main screen for customers with featured cars
 */
public class CustomerHomeActivity extends AppCompatActivity implements CarAdapter.OnCarClickListener {

    private TextView welcomeText, walletBalance;
    private RecyclerView featuredCarsRecycler;
    private CarAdapter carAdapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        updateUserInfo();
        loadFeaturedCars();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUserInfo();
    }

    private void initViews() {
        welcomeText = findViewById(R.id.welcomeText);
        walletBalance = findViewById(R.id.walletBalance);
        featuredCarsRecycler = findViewById(R.id.featuredCarsRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        carAdapter = new CarAdapter(this, this);
        featuredCarsRecycler.setLayoutManager(new LinearLayoutManager(this));
        featuredCarsRecycler.setAdapter(carAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadFeaturedCars);
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);

        // Navigation buttons
        findViewById(R.id.browseCarsBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, BrowseCarsActivity.class)));

        findViewById(R.id.myBookingsBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, MyBookingsActivity.class)));

        findViewById(R.id.walletBtn).setOnClickListener(v -> startActivity(new Intent(this, WalletActivity.class)));

        findViewById(R.id.profileBtn).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.logoutBtn).setOnClickListener(v -> showLogoutDialog());
    }

    private void updateUserInfo() {
        welcomeText.setText(String.format("Hello, %s!", sessionManager.getFullName()));
        walletBalance.setText(String.format("$%.2f", sessionManager.getWalletBalance()));
    }

    private void loadFeaturedCars() {
        showLoading(true);

        String url = ApiHelper.URL_GET_CARS + "?featured=true";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            List<Car> cars = parseCars(response.getJSONArray("cars"));
                            updateUI(cars);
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

    private void updateUI(List<Car> cars) {
        if (cars.isEmpty()) {
            showEmptyView(true);
        } else {
            showEmptyView(false);
            carAdapter.setCarList(cars);
        }
    }

    private void showLoading(boolean show) {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmptyView(boolean show) {
        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        featuredCarsRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.confirm_logout)
                .setPositiveButton(R.string.logout, (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onCarClick(Car car) {
        Intent intent = new Intent(this, CarDetailActivity.class);
        intent.putExtra("car_id", car.getId());
        intent.putExtra("car_name", car.getName());
        intent.putExtra("car_type", car.getTypeName());
        intent.putExtra("car_brand", car.getBrand());
        intent.putExtra("car_model", car.getModel());
        intent.putExtra("car_year", car.getYear());
        intent.putExtra("car_color", car.getColor());
        intent.putExtra("car_price", car.getDailyPrice());
        intent.putExtra("car_seats", car.getSeats());
        intent.putExtra("car_fuel", car.getFuelType());
        intent.putExtra("car_transmission", car.getTransmission());
        intent.putExtra("car_description", car.getDescription());
        intent.putExtra("car_image", car.getImageUrl());
        intent.putExtra("car_available", car.isAvailable());
        startActivity(intent);
    }
}
