package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONException;
import org.json.JSONObject;

// Main Activity
// Handles User Login Process
public class MainActivity extends AppCompatActivity {

    // UI Components
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private Button loginButton;
    private TextView registerLink;
    private ProgressBar progressBar;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent Oncreate Method
        super.onCreate(savedInstanceState);

        // Set Login Layout
        setContentView(R.layout.activity_main);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // If User Already Logged In, Go To Dashboard
        if (sessionManager.isLoggedIn()) {

            navigateToDashboard();
            return;
        }

        // Initialize Views
        initViews();

        // Setup Click Listeners
        setupListeners();
    }

    // Initialize All UI Components
    private void initViews() {

        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);
        progressBar = findViewById(R.id.progressBar);
    }

    // Setup Button And Text Click Listeners
    private void setupListeners() {

        // Login Button Click
        loginButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                attemptLogin();
            }
        });

        // Register Link Click
        registerLink.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    // Validate Input And Start Login
    private void attemptLogin() {

        // Clear Previous Errors
        emailLayout.setError(null);
        passwordLayout.setError(null);

        // Get Input Values
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Simple Validation
        if (email.equals("")) {

            emailLayout.setError("Email is required");
            return;
        }

        if (password.equals("")) {

            passwordLayout.setError("Password is required");
            return;
        }

        // Perform Login Request
        performLogin(email, password);
    }

    // Send Login Request Using Volley
    private void performLogin(String email, String password) {

        // Show Loading
        showLoading(true);

        // Create Request Body
        JSONObject requestBody = new JSONObject();

        try {

            requestBody.put("email", email);
            requestBody.put("password", password);
        }

        catch (JSONException e) {

            e.printStackTrace();
        }

        // Create Volley Request
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ApiHelper.URL_LOGIN, requestBody,
                new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {

                        // Hide Loading
                        showLoading(false);

                        try {

                            if (response.getBoolean("success")) {

                                // Get User Object
                                JSONObject user = response.getJSONObject("user");

                                // Create User Session
                                sessionManager.createSession(user.getInt("id"), user.getString("email"),
                                        user.getString("full_name"), user.optString("phone", ""),
                                        user.getString("role"), user.optDouble("wallet_balance", 0),
                                        user.optString("profile_image", ""));

                                // Show Success Message
                                Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                                // Go To Dashboard
                                navigateToDashboard();
                            }

                else {

                                // Login Failed
                                Toast.makeText(MainActivity.this, "Login Failed", Toast.LENGTH_LONG).show();
                            }

                        }

                catch (JSONException e) {

                            Toast.makeText(MainActivity.this, "Server Error", Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        // Hide Loading
                        showLoading(false);

                        // Show Network Error
                        Toast.makeText(MainActivity.this, "Network Error", Toast.LENGTH_LONG).show();
                    }
                });

        // Add Request To Queue
        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Navigate User Based On Role
    private void navigateToDashboard() {

        Intent intent;
        String role = sessionManager.getRole();

        if (role.equals("manager")) {

            intent = new Intent(MainActivity.this, ManagerDashboardActivity.class);
        }

        else if (role.equals("employee")) {

            intent = new Intent(MainActivity.this, EmployeeDashboardActivity.class);
        }

        else {

            intent = new Intent(MainActivity.this, CustomerHomeActivity.class);
        }

        // Clear Back Stack
        startActivity(intent);
        finish();
    }

    // Show Or Hide Loading Indicator
    private void showLoading(boolean show) {

        if (show) {

            progressBar.setVisibility(View.VISIBLE);
            loginButton.setEnabled(false);
        }

        else {

            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
        }

    }

}