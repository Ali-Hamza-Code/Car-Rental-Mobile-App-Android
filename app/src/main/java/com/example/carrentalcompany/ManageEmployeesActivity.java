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

/**
 * Manage Employees Activity - View all employees (Manager only)
 */
public class ManageEmployeesActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView usersRecycler;
    private UserAdapter userAdapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_employees);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadEmployees();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        usersRecycler = findViewById(R.id.usersRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.employees);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(this);
        usersRecycler.setLayoutManager(new LinearLayoutManager(this));
        usersRecycler.setAdapter(userAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadEmployees);
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent);
    }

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
                            List<User> users = parseUsers(response.getJSONArray("users"));
                            if (users.isEmpty()) {
                                showEmptyView(true);
                            } else {
                                showEmptyView(false);
                                userAdapter.setUsers(users);
                            }
                        } else {
                            showEmptyView(true);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                        showEmptyView(true);
                    }
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                    showEmptyView(true);
                });

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private List<User> parseUsers(JSONArray usersArray) throws JSONException {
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

    private void showLoading(boolean show) {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmptyView(boolean show) {
        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        usersRecycler.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
