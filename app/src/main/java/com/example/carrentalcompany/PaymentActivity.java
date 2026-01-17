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

/**
 * Payment Activity - Process payment from wallet for a booking
 */
public class PaymentActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView carNameText, totalPriceText, walletBalanceText, newBalanceText;
    private Button payButton;
    private ProgressBar progressBar;

    private SessionManager sessionManager;
    private int bookingId;
    private double totalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        sessionManager = new SessionManager(this);

        initViews();
        setupToolbar();
        loadPaymentDetails();
        setupListeners();
    }

    private void initViews() {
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

    private void loadPaymentDetails() {
        Intent intent = getIntent();
        bookingId = intent.getIntExtra("booking_id", 0);
        totalPrice = intent.getDoubleExtra("total_price", 0);
        String carName = intent.getStringExtra("car_name");

        carNameText.setText(carName);
        totalPriceText.setText(String.format("$%.2f", totalPrice));

        double walletBalance = sessionManager.getWalletBalance();
        walletBalanceText.setText(String.format("$%.2f", walletBalance));

        double newBalance = walletBalance - totalPrice;
        newBalanceText.setText(String.format("$%.2f", newBalance));

        if (newBalance < 0) {
            newBalanceText.setTextColor(getResources().getColor(R.color.error, null));
            payButton.setEnabled(false);
            payButton.setText(R.string.insufficient_balance);
        }
    }

    private void setupListeners() {
        payButton.setOnClickListener(v -> processPayment());

        findViewById(R.id.topupLink).setOnClickListener(v -> {
            Intent intent = new Intent(this, WalletActivity.class);
            startActivity(intent);
        });
    }

    private void processPayment() {
        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("user_id", sessionManager.getUserId());
            requestBody.put("booking_id", bookingId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_WALLET_PAY,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            double newBalance = response.getDouble("new_balance");
                            sessionManager.updateWalletBalance(newBalance);

                            Toast.makeText(this, R.string.payment_successful, Toast.LENGTH_SHORT).show();

                            // Go to bookings
                            Intent intent = new Intent(this, MyBookingsActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();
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
        payButton.setEnabled(!show);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPaymentDetails();
    }
}
