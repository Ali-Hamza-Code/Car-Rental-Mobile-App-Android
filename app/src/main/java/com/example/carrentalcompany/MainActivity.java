package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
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
 * Login Activity - Main entry point for authentication
 */
public class MainActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailInput, passwordInput;
    private Button loginButton;
    private TextView registerLink;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        // Check if already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());

        registerLink.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        // Reset errors
        emailLayout.setError(null);
        passwordLayout.setError(null);

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Validate
        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_email_required));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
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

        // Perform login
        performLogin(email, password);
    }

    private void performLogin(String email, String password) {
        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("email", email);
            requestBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_LOGIN,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            JSONObject user = response.getJSONObject("user");

                            // Create session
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
                            String message = response.optString("message", getString(R.string.error_login_failed));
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
        loginButton.setEnabled(!show);
    }
}