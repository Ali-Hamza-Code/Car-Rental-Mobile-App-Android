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
 * Employee Dashboard Activity - Main screen for employees
 */
public class EmployeeDashboardActivity extends AppCompatActivity {

    private TextView welcomeText, pendingBookingsText, inProgressBookingsText;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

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
        pendingBookingsText = findViewById(R.id.pendingBookingsText);
        inProgressBookingsText = findViewById(R.id.inProgressBookingsText);
        progressBar = findViewById(R.id.progressBar);

        welcomeText.setText(String.format("Welcome, %s", sessionManager.getFullName()));
    }

    private void setupListeners() {
        // Assigned Bookings
        findViewById(R.id.assignedBookingsBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, AssignedBookingsActivity.class)));

        // Browse Cars (read-only)
        findViewById(R.id.browseCarsBtn)
                .setOnClickListener(v -> startActivity(new Intent(this, BrowseCarsActivity.class)));

        // Profile
        findViewById(R.id.profileBtn).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        // Logout
        findViewById(R.id.logoutBtn).setOnClickListener(v -> showLogoutDialog());
    }

    private void loadDashboardData() {
        progressBar.setVisibility(View.VISIBLE);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_BOOKINGS,
                null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray bookings = response.getJSONArray("bookings");
                            int pending = 0;
                            int inProgress = 0;

                            for (int i = 0; i < bookings.length(); i++) {
                                String status = bookings.getJSONObject(i).getString("status");
                                if (status.equals("pending") || status.equals("confirmed")) {
                                    pending++;
                                } else if (status.equals("in_progress")) {
                                    inProgress++;
                                }
                            }

                            pendingBookingsText.setText(String.valueOf(pending));
                            inProgressBookingsText.setText(String.valueOf(inProgress));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show();
                });

        ApiHelper.getInstance(this).addToRequestQueue(request);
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
