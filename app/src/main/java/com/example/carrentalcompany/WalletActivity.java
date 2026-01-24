package com.example.carrentalcompany;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.adapters.TransactionAdapter;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.helpers.SessionManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class WalletActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView balanceText;
    private Button topupButton;
    private RecyclerView transactionsRecycler;
    private TransactionAdapter transactionAdapter;
    private ProgressBar progressBar;
    private TextView emptyView;

    private SessionManager sessionManager;

    // Activity entry point: initialize UI and load wallet data
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupListeners();
        loadWalletData();
    }

    // Find and initialize all UI components
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        balanceText = findViewById(R.id.balanceText);
        topupButton = findViewById(R.id.topupButton);
        transactionsRecycler = findViewById(R.id.transactionsRecycler);
        progressBar = findViewById(R.id.progressBar);
        emptyView = findViewById(R.id.emptyView);
    }

    // Setup toolbar title and back navigation
    private void setupToolbar() {

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {

            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.wallet);
        }

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // Setup RecyclerView and attach adapter
    private void setupRecyclerView() {

        transactionAdapter = new TransactionAdapter(this);
        transactionsRecycler.setLayoutManager(new LinearLayoutManager(this));
        transactionsRecycler.setAdapter(transactionAdapter);
    }

    // Setup button click listeners
    private void setupListeners() {

        topupButton.setOnClickListener(v -> showTopupDialog());
    }

    // Load wallet balance and transactions from the server
    private void loadWalletData() {

        showLoading(true);

        String url = ApiHelper.URL_GET_WALLET + "?user_id=" + sessionManager.getUserId();

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,

                response -> {

                    showLoading(false);

                    try {

                        if (response.getBoolean("success")) {

                            double balance = response.getDouble("balance");
                            sessionManager.updateWalletBalance(balance);
                            balanceText.setText(String.format("$%.2f", balance));

                            JSONArray transactions = response.getJSONArray("transactions");

                            if (transactions.length() == 0) {

                                emptyView.setVisibility(View.VISIBLE);
                                transactionsRecycler.setVisibility(View.GONE);
                                transactionAdapter.setTransactions(new JSONArray());
                            }

                            else {

                                emptyView.setVisibility(View.GONE);
                                transactionsRecycler.setVisibility(View.VISIBLE);
                                transactionAdapter.setTransactions(transactions);
                            }

                        }

                        else {

                            emptyView.setVisibility(View.VISIBLE);
                            transactionsRecycler.setVisibility(View.GONE);
                            transactionAdapter.setTransactions(new JSONArray());
                            Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                        }

                    }

                    catch (JSONException e) {

                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                        emptyView.setVisibility(View.VISIBLE);
                        transactionsRecycler.setVisibility(View.GONE);
                        transactionAdapter.setTransactions(new JSONArray());
                    }

                },

                error -> {

                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();

                    emptyView.setVisibility(View.VISIBLE);
                    transactionsRecycler.setVisibility(View.GONE);
                    transactionAdapter.setTransactions(new JSONArray());
                }

        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Show a dialog to enter the top-up amount
    private void showTopupDialog() {

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_topup, null);
        EditText amountInput = dialogView.findViewById(R.id.amountInput);

        new AlertDialog.Builder(this).setTitle(R.string.top_up).setView(dialogView).setPositiveButton(R.string.confirm, (dialog, which) -> {

                    String amountStr = amountInput.getText().toString().trim();

                    if (!amountStr.isEmpty()) {

                        try {

                            double amount = Double.parseDouble(amountStr);

                            if (amount > 0) {

                                processTopup(amount);
                            }

                            else {

                                Toast.makeText(this, "Amount must be positive", Toast.LENGTH_SHORT).show();
                            }

                        }

                        catch (NumberFormatException e) {

                            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                        }

                    }

                }).setNegativeButton(R.string.cancel, null).show();
    }

    // Send top-up request to the server and update wallet data
    private void processTopup(double amount) {

        showLoading(true);

        JSONObject requestBody = new JSONObject();

        try {

            requestBody.put("user_id", sessionManager.getUserId());
            requestBody.put("amount", amount);
        }

        catch (JSONException e) {

            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, ApiHelper.URL_WALLET_TOPUP, requestBody,

                response -> {

                    showLoading(false);

                    try {

                        if (response.getBoolean("success")) {

                            double newBalance = response.getDouble("new_balance");
                            sessionManager.updateWalletBalance(newBalance);
                            balanceText.setText(String.format("$%.2f", newBalance));
                            Toast.makeText(this, R.string.success, Toast.LENGTH_SHORT).show();
                            loadWalletData();
                        }

                        else {

                            String message = response.optString("message", getString(R.string.error_server));
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }

                    }

                    catch (JSONException e) {

                        Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
                    }
                },

                error -> {

                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                }

        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    // Show or hide the loading progress bar
    private void showLoading(boolean show) {

        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}