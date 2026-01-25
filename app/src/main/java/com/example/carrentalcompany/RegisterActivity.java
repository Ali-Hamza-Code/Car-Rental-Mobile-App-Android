package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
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

// Register Activity
// Handles New User Registration
public class RegisterActivity extends AppCompatActivity {

    // Input Layouts
    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmPasswordLayout;

    // Input Fields
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText phoneInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmPasswordInput;

    // Other UI Components
    private Spinner roleSpinner;
    private Button registerButton;
    private TextView loginLink;
    private ProgressBar progressBar;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent Oncreate Method
        super.onCreate(savedInstanceState);

        // Set Register Layout
        setContentView(R.layout.activity_register);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Initialize Views
        initViews();

        // Setup Role Spinner
        setupSpinner();

        // Setup Click Listeners
        setupListeners();
    }

    // Initialize All UI Components
    private void initViews() {

        nameLayout = findViewById(R.id.nameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        confirmPasswordLayout = findViewById(R.id.confirmPasswordLayout);

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);

        roleSpinner = findViewById(R.id.roleSpinner);
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);
        progressBar = findViewById(R.id.progressBar);
    }

    // Setup Spinner With User Roles
    private void setupSpinner() {

        String[] roles = { "Customer", "Employee", "Manager" };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);
    }

    // Setup Button And Text Click Listeners
    private void setupListeners() {

        // Register Button Click
        registerButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                attemptRegister();
            }
        });

        // Login Link Click
        loginLink.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                finish();
            }
        });
    }

    // Validate Input And Start Registration
    private void attemptRegister() {

        // Clear Previous Errors
        nameLayout.setError(null);
        emailLayout.setError(null);
        phoneLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);

        // Get Input Values
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Simple Validation
        if (name.equals("")) {

            nameLayout.setError("Name is required");
            return;
        }

        if (email.equals("")) {

            emailLayout.setError("Email is required");
            return;
        }

        if (phone.equals("")) {

            phoneLayout.setError("Phone number is required");
            return;
        }

        if (password.equals("")) {

            passwordLayout.setError("Password is required");
            return;
        }

        if (!password.equals(confirmPassword)) {

            confirmPasswordLayout.setError("Passwords do not match");
            return;
        }

        // Get Selected Role
        String role = getSelectedRole();

        // Perform Registration Request
        performRegister(name, email, phone, password, role);
    }

    // Convert Spinner Position To Role Value
    private String getSelectedRole() {

        int position = roleSpinner.getSelectedItemPosition();

        if (position == 1) {

            return "employee";
        }

        else if (position == 2) {

            return "manager";
        }

        else {

            return "customer";
        }
    }

    // Send Registration Request Using Volley
    private void performRegister(String name, String email, String phone,
            String password, String role) {

        // Show Loading
        showLoading(true);

        // Create Request Body
        JSONObject requestBody = new JSONObject();

        try {

            requestBody.put("full_name", name);
            requestBody.put("email", email);
            requestBody.put("phone", phone);
            requestBody.put("password", password);
            requestBody.put("role", role);
        }

        catch (JSONException e) {

            e.printStackTrace();
        }

        // Create Volley Request
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ApiHelper.URL_REGISTER, requestBody,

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
                                Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT)
                                        .show();

                                // Go To Dashboard
                                navigateToDashboard();
                            }

                else {

                                // Registration Failed
                                Toast.makeText(RegisterActivity.this, "Registration Failed", Toast.LENGTH_LONG).show();
                            }

                        }

                catch (JSONException e) {

                            Toast.makeText(RegisterActivity.this, "Server Error", Toast.LENGTH_LONG).show();
                        }

                    }

                },

                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {

                        // Hide Loading
                        showLoading(false);

                        // Show Network Error
                        Toast.makeText(RegisterActivity.this, "Network Error", Toast.LENGTH_LONG).show();
                    }

                }

        );

        // Add Request To Queue
        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Navigate User To Dashboard Based On Role
    private void navigateToDashboard() {

        Intent intent;
        String role = sessionManager.getRole();

        if (role.equals("manager")) {

            intent = new Intent(RegisterActivity.this, ManagerDashboardActivity.class);
        }

        else if (role.equals("employee")) {

            intent = new Intent(RegisterActivity.this, EmployeeDashboardActivity.class);
        }

        else {

            intent = new Intent(RegisterActivity.this, CustomerHomeActivity.class);
        }

        // Start Dashboard Activity
        startActivity(intent);

        // Close Register Screen
        finish();
    }

    // Show Or Hide Loading Indicator
    private void showLoading(boolean show) {

        if (show) {

            progressBar.setVisibility(View.VISIBLE);
            registerButton.setEnabled(false);
        }

        else {

            progressBar.setVisibility(View.GONE);
            registerButton.setEnabled(true);
        }

    }

}