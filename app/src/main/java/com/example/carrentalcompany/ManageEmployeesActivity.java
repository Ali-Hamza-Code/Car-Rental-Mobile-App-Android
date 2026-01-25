package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.adapters.UserAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.models.User;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

// Manage Employees Activity
// View All Employees (Manager Only)
public class ManageEmployeesActivity extends AppCompatActivity {

    // Toolbar
    private Toolbar toolbar;

    // RecyclerView Components
    private RecyclerView usersRecycler;
    private UserAdapter userAdapter;

    // Swipe Refresh
    private SwipeRefreshLayout swipeRefresh;

    // Progress And Empty View
    private ProgressBar progressBar;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent onCreate
        super.onCreate(savedInstanceState);

        // Set Layout
        setContentView(R.layout.activity_manage_employees);

        // Initialize Views
        initViews();

        // Setup Toolbar
        setupToolbar();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Swipe Refresh Listener
        setupListeners();

        // Load Employees From Server
        loadEmployees();
    }

    // Link Java Variables With XML Views
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        usersRecycler = findViewById(R.id.usersRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    // Setup Toolbar Title And Back Button
    private void setupToolbar() {

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar().setTitle("Employees");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    // Setup RecyclerView And Adapter
    private void setupRecyclerView() {

        userAdapter = new UserAdapter(this);
        usersRecycler.setLayoutManager(new LinearLayoutManager(this));
        usersRecycler.setAdapter(userAdapter);
    }

    // Setup Swipe Refresh Listener
    private void setupListeners() {

        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadEmployees();
            }
        });
    }

    // Load Employees From Server
    private void loadEmployees() {

        showLoading(true);

        String url = ApiHelper.URL_GET_USERS + "?role=employee";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {

                    showLoading(false);

                    try {

                        if (response.getBoolean("success")) {

                            List<User> users =
                                    parseUsers(response.getJSONArray("users"));

                            if (users.isEmpty()) {

                                userAdapter.setUsers(new ArrayList<>());
                                showEmptyView(true);
                            }

                            else {

                                showEmptyView(false);
                                userAdapter.setUsers(users);
                            }
                        }

                        else {

                            userAdapter.setUsers(new ArrayList<>());
                            showEmptyView(true);
                        }

                    } catch (JSONException e) {

                        Toast.makeText(
                                ManageEmployeesActivity.this,
                                "Server Error",
                                Toast.LENGTH_SHORT).show();

                        userAdapter.setUsers(new ArrayList<>());
                        showEmptyView(true);
                    }
                },
                error -> {

                    showLoading(false);

                    Toast.makeText(
                            ManageEmployeesActivity.this,
                            "Network Error",
                            Toast.LENGTH_LONG).show();

                    userAdapter.setUsers(new ArrayList<>());
                    showEmptyView(true);
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Convert JSON Array To List<User>
    private List<User> parseUsers(JSONArray usersArray)
            throws JSONException {

        List<User> users = new ArrayList<>();

        for (int i = 0; i < usersArray.length(); i++) {

            JSONObject json = usersArray.getJSONObject(i);

            User user = new User();

            user.setId(json.getInt("id"));
            user.setEmail(json.getString("email"));
            user.setFullName(json.getString("full_name"));
            user.setPhone(json.optString("phone", ""));
            user.setRole(json.getString("role"));
            user.setActive(json.optInt("is_active", 1) == 1);

            users.add(user);
        }

        return users;
    }

    // Show Or Hide Loading
    private void showLoading(boolean show) {

        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // Show Or Hide Empty View
    private void showEmptyView(boolean show) {

        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        usersRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}