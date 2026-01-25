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
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

// Manager Dashboard Activity
// Main Screen For Manager
public class ManagerDashboardActivity extends AppCompatActivity {

    // Text Views
    private TextView welcomeText;
    private TextView totalCarsText;
    private TextView activeBookingsText;
    private TextView totalRevenueText;

    // Progress Bar
    private ProgressBar progressBar;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_manager_dashboard);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Initialize Views
        initViews();

        // Setup Buttons Click Listeners
        setupListeners();

        // Load Dashboard Data From Server
        loadDashboardData();
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Reload Data When Returning To Screen
        loadDashboardData();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        welcomeText = findViewById(R.id.welcomeText);
        totalCarsText = findViewById(R.id.totalCarsText);
        activeBookingsText = findViewById(R.id.activeBookingsText);
        totalRevenueText = findViewById(R.id.totalRevenueText);
        progressBar = findViewById(R.id.progressBar);

        // Set Welcome Text Using Manager Name
        welcomeText.setText("Welcome, " + sessionManager.getFullName());
    }

    // Setup All Buttons Click Listeners
    private void setupListeners() {

        // Manage Cars Button
        findViewById(R.id.manageCarsBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        startActivity(new Intent(ManagerDashboardActivity.this, ManageCarsActivity.class));
                    }

        });

        // Add Car Button
        findViewById(R.id.addCarBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        startActivity(new Intent(ManagerDashboardActivity.this, AddEditCarActivity.class));
                    }
        });

        // All Bookings Button
        findViewById(R.id.allBookingsBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        startActivity(new Intent(
                                ManagerDashboardActivity.this,
                                AllBookingsActivity.class));
                    }
                });

        // Manage Employees Button
        findViewById(R.id.manageEmployeesBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        startActivity(new Intent(ManagerDashboardActivity.this, ManageEmployeesActivity.class));
                    }
        });

        // Profile Button
        findViewById(R.id.profileBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        startActivity(new Intent(ManagerDashboardActivity.this, ProfileActivity.class));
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

    // Load Dashboard Statistics From Server
    private void loadDashboardData() {

        // Show Loading While Fetching Data
        progressBar.setVisibility(View.VISIBLE);

        // Request To Get Cars Count
        JsonObjectRequest carsRequest = new JsonObjectRequest(Request.Method.GET, ApiHelper.URL_GET_CARS, null,

                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        try {

                            if (response.getBoolean("success")) {

                                JSONArray carsArray = response.getJSONArray("cars");

                                // Set Total Cars Count
                                totalCarsText.setText(String.valueOf(carsArray.length()));
                            }

                        }

                        catch (JSONException e) {

                            e.printStackTrace();
                        }

                    }

                },
                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        // Ignore Error For Cars Count
                    }

                }

        );

        // Request To Get Bookings Count And Total Revenue
        JsonObjectRequest bookingsRequest = new JsonObjectRequest(Request.Method.GET, ApiHelper.URL_GET_BOOKINGS, null,

                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        // Hide Loading After Response
                        progressBar.setVisibility(View.GONE);

                        try {

                            if (response.getBoolean("success")) {

                                JSONArray bookingsArray = response.getJSONArray("bookings");

                                int activeBookings = 0;
                                double totalRevenue = 0;

                                // Loop Through All Bookings
                                for (int i = 0; i < bookingsArray.length(); i++) {

                                    JSONObject booking = bookingsArray.getJSONObject(i);

                                    String status = booking.getString("status");

                                    String paymentStatus = booking.getString("payment_status");

                                    // Count Active Bookings
                                    if (status.equals("confirmed") || status.equals("in_progress")) {

                                        activeBookings++;
                                    }

                                    // Calculate Total Revenue (Paid Only)
                                    if (paymentStatus.equals("paid")) {

                                        totalRevenue += booking.getDouble("total_price");
                                    }

                                }

                                // Update UI Values
                                activeBookingsText.setText(String.valueOf(activeBookings));

                                totalRevenueText.setText("$" + (int) totalRevenue);
                            }

                        }

                        catch (JSONException e) {

                            e.printStackTrace();
                        }

                    }

                },

                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        progressBar.setVisibility(View.GONE);

                        Toast.makeText(ManagerDashboardActivity.this, R.string.error_network, Toast.LENGTH_SHORT).show();
                    }

                }

        );

        // Add Requests To Volley Queue
        ApiHelper.getInstance(this).addToRequestQueue(carsRequest);
        ApiHelper.getInstance(this).addToRequestQueue(bookingsRequest);
    }

    // Show Logout Confirmation Dialog
    private void showLogoutDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle(R.string.logout);
        builder.setMessage(R.string.confirm_logout);

        builder.setPositiveButton(R.string.logout, (dialog, which) -> {

                    // Clear Session Data
                    sessionManager.logout();

                    // Go Back To Login Screen
                    Intent intent = new Intent(ManagerDashboardActivity.this, MainActivity.class);

                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish();
                });

        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

}