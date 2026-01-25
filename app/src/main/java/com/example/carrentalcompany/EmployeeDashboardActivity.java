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

// Employee Dashboard Activity
// This screen is used by employees to see booking statistics
// and navigate to main employee features
public class EmployeeDashboardActivity extends AppCompatActivity {

    // TextView for welcome message
    private TextView welcomeText;

    // TextView for pending bookings count
    private TextView pendingBookingsText;

    // TextView for in-progress bookings count
    private TextView inProgressBookingsText;

    // ProgressBar to show loading while fetching data
    private ProgressBar progressBar;

    // SessionManager to access logged-in employee data
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call parent onCreate method
        super.onCreate(savedInstanceState);

        // Set activity layout
        setContentView(R.layout.activity_employee_dashboard);

        // Initialize session manager
        sessionManager = new SessionManager(this);

        // Initialize all views from XML
        initViews();

        // Setup click listeners for buttons
        setupListeners();

        // Load dashboard statistics from server
        loadDashboardData();
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Reload dashboard data when returning to this screen
        // This ensures numbers are always updated
        loadDashboardData();
    }

    // Initialize and link all views with XML
    private void initViews() {

        welcomeText = findViewById(R.id.welcomeText);
        pendingBookingsText = findViewById(R.id.pendingBookingsText);
        inProgressBookingsText = findViewById(R.id.inProgressBookingsText);
        progressBar = findViewById(R.id.progressBar);

        // Set welcome message using employee full name
        welcomeText.setText("Welcome, " + sessionManager.getFullName());
    }

    // Setup all click listeners for dashboard buttons
    private void setupListeners() {

        // Open assigned bookings screen
        findViewById(R.id.assignedBookingsBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        Intent intent = new Intent(EmployeeDashboardActivity.this, AssignedBookingsActivity.class);

                        startActivity(intent);
                    }

        });

        // Open browse cars screen (read only)
        findViewById(R.id.browseCarsBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        Intent intent = new Intent(EmployeeDashboardActivity.this, BrowseCarsActivity.class);

                        startActivity(intent);
                    }

        });

        // Open profile screen
        findViewById(R.id.profileBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        Intent intent = new Intent(EmployeeDashboardActivity.this, ProfileActivity.class);

                        startActivity(intent);
                    }

        });

        // Logout button
        findViewById(R.id.logoutBtn).setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {

                        showLogoutDialog();
                    }
        });

    }

    // Load dashboard data (pending & in-progress bookings)
    private void loadDashboardData() {

        // Show progress bar while loading data
        progressBar.setVisibility(View.VISIBLE);

        // Create GET request to fetch all bookings
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, ApiHelper.URL_GET_BOOKINGS, null, response -> {

                    // Hide progress bar after response
                    progressBar.setVisibility(View.GONE);

                    try {

                        if (response.getBoolean("success")) {

                            JSONArray bookings = response.getJSONArray("bookings");

                            int pending = 0;
                            int inProgress = 0;

                            // Loop through all bookings
                            for (int i = 0; i < bookings.length(); i++) {

                                String status = bookings.getJSONObject(i).getString("status");

                                // Count pending and confirmed bookings
                                if (status.equals("pending") || status.equals("confirmed")) {

                                    pending++;
                                }
                                // Count in-progress bookings
                                else if (status.equals("in_progress")) {

                                    inProgress++;
                                }

                            }

                            // Update UI with calculated values
                            pendingBookingsText.setText(String.valueOf(pending));

                            inProgressBookingsText.setText(String.valueOf(inProgress));
                        }

                    }

                    catch (JSONException e) {

                        // JSON parsing error
                        Toast.makeText(EmployeeDashboardActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                    }
                },

                error -> {

                    // Hide progress bar on error
                    progressBar.setVisibility(View.GONE);

                    // Network error
                    Toast.makeText(EmployeeDashboardActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                }

        );

        // Add request to Volley request queue
        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Show logout confirmation dialog
    private void showLogoutDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");

        builder.setPositiveButton("Logout", (dialog, which) -> {

                    // Clear session data
                    sessionManager.logout();

                    // Go back to login screen
                    Intent intent = new Intent(EmployeeDashboardActivity.this, MainActivity.class);

                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish();
                });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}