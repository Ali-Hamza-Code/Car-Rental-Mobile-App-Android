package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;

/**
 * Manager Dashboard Activity - Main screen for managers
 */
public class ManagerDashboardActivity extends AppCompatActivity {

    private TextView welcomeText, totalCarsText, activeBookingsText, totalRevenueText;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_dashboard);

        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void initViews() {
        welcomeText = findViewById(R.id.welcomeText);
        totalCarsText = findViewById(R.id.totalCarsText);
        activeBookingsText = findViewById(R.id.activeBookingsText);
        totalRevenueText = findViewById(R.id.totalRevenueText);
        progressBar = findViewById(R.id.progressBar);

        welcomeText.setText(String.format("Welcome, %s", sessionManager.getFullName()));
    }

    private void setupListeners() {
        // Manage Cars
        findViewById(R.id.manageCarsBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, ManageCarsActivity.class)));

        // Add New Car
        findViewById(R.id.addCarBtn).setOnClickListener(v -> startActivity(new Intent(this, AddEditCarActivity.class)));

        // All Bookings
        findViewById(R.id.allBookingsBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, AllBookingsActivity.class)));

        // Manage Employees
        findViewById(R.id.manageEmployeesBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, ManageEmployeesActivity.class)));

        // Profile
        findViewById(R.id.profileBtn).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        // Logout
        findViewById(R.id.logoutBtn).setOnClickListener(v -> showLogoutDialog());
    }

    private void loadDashboardData() {
        progressBar.setVisibility(View.VISIBLE);

        // Load cars count
        JsonObjectRequest carsRequest = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_CARS,
                null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray cars = response.getJSONArray("cars");
                            totalCarsText.setText(String.valueOf(cars.length()));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                });

        // Load bookings count
        JsonObjectRequest bookingsRequest = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_BOOKINGS,
                null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray bookings = response.getJSONArray("bookings");
                            int active = 0;
                            double revenue = 0;

                            for (int i = 0; i < bookings.length(); i++) {
                                String status = bookings.getJSONObject(i).getString("status");
                                String paymentStatus = bookings.getJSONObject(i).getString("payment_status");

                                if (status.equals("confirmed") || status.equals("in_progress")) {
                                    active++;
                                }
                                if (paymentStatus.equals("paid")) {
                                    revenue += bookings.getJSONObject(i).getDouble("total_price");
                                }
                            }

                            activeBookingsText.setText(String.valueOf(active));
                            totalRevenueText.setText(String.format("$%.0f", revenue));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show();
                });

        ApiHelper.getInstance(this).addToRequestQueue(carsRequest);
        ApiHelper.getInstance(this).addToRequestQueue(bookingsRequest);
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
}
