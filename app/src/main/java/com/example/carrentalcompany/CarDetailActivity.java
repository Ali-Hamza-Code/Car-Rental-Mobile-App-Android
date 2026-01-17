package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;

/**
 * Car Detail Activity - Shows full car details with booking option
 */
public class CarDetailActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private ImageView carImage;
    private TextView carName, carType, carPrice, carDescription;
    private TextView carBrand, carModel, carYear, carColor;
    private TextView carSeats, carFuel, carTransmission;
    private TextView availabilityBadge;
    private Button bookButton;

    private int carId;
    private boolean carAvailable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_detail);

        initViews();
        setupToolbar();
        loadCarDetails();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        carImage = findViewById(R.id.carImage);
        carName = findViewById(R.id.carName);
        carType = findViewById(R.id.carType);
        carPrice = findViewById(R.id.carPrice);
        carDescription = findViewById(R.id.carDescription);
        carBrand = findViewById(R.id.carBrand);
        carModel = findViewById(R.id.carModel);
        carYear = findViewById(R.id.carYear);
        carColor = findViewById(R.id.carColor);
        carSeats = findViewById(R.id.carSeats);
        carFuel = findViewById(R.id.carFuel);
        carTransmission = findViewById(R.id.carTransmission);
        availabilityBadge = findViewById(R.id.availabilityBadge);
        bookButton = findViewById(R.id.bookButton);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.car_details);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadCarDetails() {
        Intent intent = getIntent();
        carId = intent.getIntExtra("car_id", 0);

        carName.setText(intent.getStringExtra("car_name"));
        carType.setText(intent.getStringExtra("car_type"));
        carPrice.setText(String.format("$%.2f%s", intent.getDoubleExtra("car_price", 0), getString(R.string.per_day)));
        carDescription.setText(intent.getStringExtra("car_description"));
        carBrand.setText(intent.getStringExtra("car_brand"));
        carModel.setText(intent.getStringExtra("car_model"));
        carYear.setText(String.valueOf(intent.getIntExtra("car_year", 0)));
        carColor.setText(intent.getStringExtra("car_color"));
        carSeats.setText(String.valueOf(intent.getIntExtra("car_seats", 5)));
        carFuel.setText(intent.getStringExtra("car_fuel"));
        carTransmission.setText(intent.getStringExtra("car_transmission"));

        carAvailable = intent.getBooleanExtra("car_available", true);
        if (carAvailable) {
            availabilityBadge.setText(R.string.available);
            availabilityBadge.setBackgroundResource(R.drawable.badge_confirmed);
            bookButton.setEnabled(true);
        } else {
            availabilityBadge.setText(R.string.not_available);
            availabilityBadge.setBackgroundResource(R.drawable.badge_cancelled);
            bookButton.setEnabled(false);
            bookButton.setText(R.string.not_available);
        }

        String imageUrl = intent.getStringExtra("car_image");
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_car_placeholder)
                    .error(R.drawable.ic_car_placeholder)
                    .centerCrop()
                    .into(carImage);
        } else {
            carImage.setImageResource(R.drawable.ic_car_placeholder);
        }
    }

    private void setupListeners() {
        bookButton.setOnClickListener(v -> {
            if (!carAvailable) {
                Toast.makeText(this, R.string.not_available, Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra("car_id", carId);
            intent.putExtra("car_name", carName.getText().toString());
            intent.putExtra("car_price", getIntent().getDoubleExtra("car_price", 0));
            intent.putExtra("car_image", getIntent().getStringExtra("car_image"));
            startActivity(intent);
        });
    }
}
