package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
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

    private double carPriceValue;
    private String carImageUrl;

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

        // Read values safely (simple defaults)
        String name = intent.getStringExtra("car_name");
        String type = intent.getStringExtra("car_type");
        String desc = intent.getStringExtra("car_description");
        String brand = intent.getStringExtra("car_brand");
        String model = intent.getStringExtra("car_model");
        String color = intent.getStringExtra("car_color");
        String fuel = intent.getStringExtra("car_fuel");
        String transmission = intent.getStringExtra("car_transmission");

        int year = intent.getIntExtra("car_year", 0);
        int seats = intent.getIntExtra("car_seats", 5);

        carPriceValue = intent.getDoubleExtra("car_price", 0);
        carImageUrl = intent.getStringExtra("car_image");

        // Set text (avoid null showing)
        carName.setText(name != null ? name : "");
        carType.setText(type != null ? type : "");
        carDescription.setText(desc != null ? desc : "");
        carBrand.setText(brand != null ? brand : "");
        carModel.setText(model != null ? model : "");
        carColor.setText(color != null ? color : "");
        carFuel.setText(fuel != null ? fuel : "");
        carTransmission.setText(transmission != null ? transmission : "");

        carYear.setText(year == 0 ? "" : String.valueOf(year));
        carSeats.setText(String.valueOf(seats));

        carPrice.setText(String.format("$%.2f%s", carPriceValue, getString(R.string.per_day)));

        // Availability
        carAvailable = intent.getBooleanExtra("car_available", true);
        if (carAvailable) {
            availabilityBadge.setText(R.string.available);
            availabilityBadge.setBackgroundResource(R.drawable.badge_confirmed);
            bookButton.setEnabled(true);
            bookButton.setText(R.string.book_now);
        } else {
            availabilityBadge.setText(R.string.not_available);
            availabilityBadge.setBackgroundResource(R.drawable.badge_cancelled);
            bookButton.setEnabled(false);
            bookButton.setText(R.string.not_available);
        }

        // Default image first
        carImage.setImageResource(R.drawable.car_placeholder);

        // Load image if URL exists
        if (carImageUrl != null && !carImageUrl.trim().isEmpty()) {
            Glide.with(this)
                    .load(carImageUrl.trim())
                    .placeholder(R.drawable.car_placeholder)
                    .error(R.drawable.car_placeholder)
                    .centerCrop()
                    .into(carImage);
        }
    }

    private void setupListeners() {
        bookButton.setOnClickListener(v -> {
            if (!carAvailable) {
                Toast.makeText(this, R.string.not_available, Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(this, BookingActivity.class);
            i.putExtra("car_id", carId);
            i.putExtra("car_name", carName.getText().toString());
            i.putExtra("car_price", carPriceValue);
            i.putExtra("car_image", carImageUrl); // may be null, BookingActivity can handle it
            startActivity(i);
        });
    }
}