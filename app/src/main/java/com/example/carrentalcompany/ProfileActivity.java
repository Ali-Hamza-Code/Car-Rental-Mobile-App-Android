package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Profile Activity - View and edit user profile
 */
public class ProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputEditText nameInput, phoneInput;
    private TextView emailText, roleText;
    private Button saveButton;
    private ProgressBar progressBar;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadProfile();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        nameInput = findViewById(R.id.nameInput);
        phoneInput = findViewById(R.id.phoneInput);
        emailText = findViewById(R.id.emailText);
        roleText = findViewById(R.id.roleText);
        saveButton = findViewById(R.id.saveButton);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.profile);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadProfile() {
        emailText.setText(sessionManager.getEmail());
        nameInput.setText(sessionManager.getFullName());
        phoneInput.setText(sessionManager.getPhone());

        String role = sessionManager.getRole();
        roleText.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
    }

    private void setupListeners() {
        saveButton.setOnClickListener(v -> updateProfile());
    }

    private void updateProfile() {
        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError(getString(R.string.error_name_required));
            return;
        }

        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("id", sessionManager.getUserId());
            requestBody.put("full_name", name);
            requestBody.put("phone", phone);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_UPDATE_USER,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            sessionManager.updateProfile(name, phone, null);
                            Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                        } else {
                            String message = response.optString("message", getString(R.string.error_server));
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                });

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!show);
    }
}
