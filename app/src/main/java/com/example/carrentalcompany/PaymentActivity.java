package com.example.carrentalcompany;

import android.content.Intent;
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

import org.json.JSONException;
import org.json.JSONObject;
public class PaymentActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private TextView carNameText;
    private TextView totalPriceText;
    private TextView walletBalanceText;
    private TextView newBalanceText;
    private Button payButton;
    private ProgressBar progressBar;
    private SessionManager sessionManager;
    private int bookingId;
    private double totalPrice;
    private String carName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        sessionManager = new SessionManager(this);

        bindViews();
        setupToolbar();
        setupListeners();

        // Load data and show it
        readIntentData();
        updateUI();
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);

        carNameText = findViewById(R.id.carName);
        totalPriceText = findViewById(R.id.totalPrice);
        walletBalanceText = findViewById(R.id.walletBalance);
        newBalanceText = findViewById(R.id.newBalance);

        payButton = findViewById(R.id.payButton);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.payment);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupListeners() {
        // Pay button
        payButton.setOnClickListener(v -> processPayment());

        // Go to wallet top up screen
        findViewById(R.id.topupLink).setOnClickListener(v -> {
            startActivity(new Intent(this, WalletActivity.class));
        });
    }

    // Read booking info passed from previous screen

    private void readIntentData() {
        Intent intent = getIntent();
        bookingId = intent.getIntExtra("booking_id", 0);
        totalPrice = intent.getDoubleExtra("total_price", 0);
        carName = intent.getStringExtra("car_name");
        if (carName == null) carName = "";
    }

    // Update all texts (car name, total price, wallet balance, new balance)

    private void updateUI() {
        carNameText.setText(carName);
        totalPriceText.setText(String.format("$%.2f", totalPrice));

        double walletBalance = sessionManager.getWalletBalance();
        walletBalanceText.setText(String.format("$%.2f", walletBalance));

        double newBalance = walletBalance - totalPrice;
        newBalanceText.setText(String.format("$%.2f", newBalance));

        // If balance is not enough, disable pay button
        if (newBalance < 0) {
            newBalanceText.setTextColor(getResources().getColor(R.color.red, null));
            payButton.setEnabled(false);
            payButton.setText(R.string.insufficient_balance);
        } else {
            // restore normal state
            newBalanceText.setTextColor(getResources().getColor(android.R.color.black, null));
            payButton.setEnabled(true);
            payButton.setText("Pay");
        }
    }

    private void processPayment() {
        showLoading(true);

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", sessionManager.getUserId());
            body.put("booking_id", bookingId);
        } catch (JSONException e) {
            showLoading(false);
            Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_WALLET_PAY,
                body,
                response -> {
                    showLoading(false);
                    handlePaymentResponse(response);
                },
                error -> {
                    showLoading(false);
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show();
                }
        );

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void handlePaymentResponse(JSONObject response) {
        try {
            if (response.getBoolean("success")) {
                // Update wallet balance saved in session
                double newBalance = response.getDouble("new_balance");
                sessionManager.updateWalletBalance(newBalance);

                Toast.makeText(this, R.string.payment_successful, Toast.LENGTH_SHORT).show();

                // Go back to bookings list
                Intent i = new Intent(this, MyBookingsActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
                finish();

            } else {
                String msg = response.optString("message", getString(R.string.error_server));
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        } catch (JSONException e) {
            Toast.makeText(this, R.string.error_server, Toast.LENGTH_SHORT).show();
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        payButton.setEnabled(!show);
    }
    @Override
    protected void onResume() {
        super.onResume();
        // If user topped up wallet then returned, refresh balance
        readIntentData();
        updateUI();
    }
}