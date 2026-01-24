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
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONException;
import org.json.JSONObject;

// Profile Activity
// View And Update User Profile
public class ProfileActivity extends AppCompatActivity {

    // Toolbar
    private Toolbar toolbar;

    // Input Fields
    private TextInputEditText nameInput;
    private TextInputEditText phoneInput;

    // Text Views
    private TextView emailText;
    private TextView roleText;

    // Button And Progress
    private Button saveButton;
    private ProgressBar progressBar;

    // Session Manager
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_profile);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Initialize Views
        initViews();

        // Setup Toolbar
        setupToolbar();

        // Load User Data
        loadProfile();

        // Setup Button Listener
        setupListeners();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        nameInput = findViewById(R.id.nameInput);
        phoneInput = findViewById(R.id.phoneInput);
        emailText = findViewById(R.id.emailText);
        roleText = findViewById(R.id.roleText);
        saveButton = findViewById(R.id.saveButton);
        progressBar = findViewById(R.id.progressBar);
    }

    // Setup Toolbar Title And Back Button
    private void setupToolbar() {

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar().setTitle("Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                finish();
            }

        });

    }

    // Load User Data From Session
    private void loadProfile() {

        emailText.setText(sessionManager.getEmail());
        nameInput.setText(sessionManager.getFullName());
        phoneInput.setText(sessionManager.getPhone());

        String role = sessionManager.getRole();
        roleText.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
    }

    // Setup Save Button Listener
    private void setupListeners() {

        saveButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {

                updateProfile();
            }

        });

    }

    // Update Profile On Server
    private void updateProfile() {

        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        // Validate Name
        if (name.isEmpty()) {

            nameInput.setError("Name is required");
            return;
        }

        showLoading(true);

        JSONObject requestBody = new JSONObject();

        try {

            requestBody.put("id", sessionManager.getUserId());
            requestBody.put("full_name", name);
            requestBody.put("phone", phone);
        }

        catch (JSONException e) {

            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ApiHelper.URL_UPDATE_USER, requestBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        showLoading(false);

                        try {

                            if (response.getBoolean("success")) {

                                sessionManager.updateProfile(name, phone, null);

                                Toast.makeText(ProfileActivity.this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();
                            }

                            else {

                                Toast.makeText(ProfileActivity.this, "Update Failed", Toast.LENGTH_LONG).show();
                            }

                        }

                        catch (JSONException e) {

                            Toast.makeText(ProfileActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                        }

                    }

                },

                new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {


                        showLoading(false);

                        Toast.makeText(ProfileActivity.this, "Network Error", Toast.LENGTH_LONG).show();
                    }

                }

        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Show Or Hide Loading
    private void showLoading(boolean show) {

        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!show);
    }

}