package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Register Activity - User registration with role selection
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout nameLayout, emailLayout, phoneLayout, passwordLayout, confirmPasswordLayout;
    private TextInputEditText nameInput, emailInput, phoneInput, passwordInput, confirmPasswordInput;
    private Spinner roleSpinner;
    private Button registerButton;
    private TextView loginLink;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new SessionManager(this);

        initViews();
        setupSpinner();
        setupListeners();
    }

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

    private void setupSpinner() {
        String[] roles = {
                getString(R.string.role_customer),
                getString(R.string.role_employee),
                getString(R.string.role_manager)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);
    }

    private void setupListeners() {
        registerButton.setOnClickListener(v -> attemptRegister());

        loginLink.setOnClickListener(v -> {
            finish();
        });
    }

    private void attemptRegister() {
        // Reset errors
        nameLayout.setError(null);
        emailLayout.setError(null);
        phoneLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Validate
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name_required));
            return;
        }

        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_email_required));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
            return;
        }

        if (phone.isEmpty()) {
            phoneLayout.setError(getString(R.string.error_phone_required));
            return;
        }

        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_password_required));
            return;
        }

        if (password.length() < 6) {
            passwordLayout.setError(getString(R.string.error_password_short));
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError(getString(R.string.error_password_mismatch));
            return;
        }

        // Get selected role
        String role = getRoleValue(roleSpinner.getSelectedItemPosition());

        // Perform registration
        performRegister(name, email, phone, password, role);
    }

    private String getRoleValue(int position) {
        switch (position) {
            case 1:
                return "employee";
            case 2:
                return "manager";
            default:
                return "customer";
        }
    }

    private void performRegister(String name, String email, String phone, String password, String role) {
        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("full_name", name);
            requestBody.put("email", email);
            requestBody.put("phone", phone);
            requestBody.put("password", password);
            requestBody.put("role", role);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_REGISTER,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            JSONObject user = response.getJSONObject("user");

                            // Create session and navigate
                            sessionManager.createSession(
                                    user.getInt("id"),
                                    user.getString("email"),
                                    user.getString("full_name"),
                                    user.optString("phone", ""),
                                    user.getString("role"),
                                    user.optDouble("wallet_balance", 0),
                                    user.optString("profile_image", ""));

                            Toast.makeText(this, R.string.success, Toast.LENGTH_SHORT).show();
                            navigateToDashboard();
                        } else {
                            String message = response.optString("message",
                                    getString(R.string.error_registration_failed));
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void navigateToDashboard() {
        Intent intent;
        String role = sessionManager.getRole();

        switch (role) {
            case "manager":
                intent = new Intent(this, ManagerDashboardActivity.class);
                break;
            case "employee":
                intent = new Intent(this, EmployeeDashboardActivity.class);
                break;
            default:
                intent = new Intent(this, CustomerHomeActivity.class);
                break;
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!show);
    }
}
