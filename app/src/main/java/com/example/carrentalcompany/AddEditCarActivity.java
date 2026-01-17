package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.carrentalcompany.helpers.ApiHelper;
import com.example.carrentalcompany.models.CarType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Add/Edit Car Activity - Create or update car details (Manager only)
 */
public class AddEditCarActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private EditText nameInput, brandInput, modelInput, yearInput, colorInput;
    private EditText licensePlateInput, priceInput, seatsInput, descriptionInput, imageUrlInput;
    private Spinner typeSpinner, fuelSpinner, transmissionSpinner;
    private Switch availableSwitch, featuredSwitch;
    private Button saveButton, deleteButton;
    private ProgressBar progressBar;

    private List<CarType> carTypes = new ArrayList<>();
    private int carId = 0;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_car);

        initViews();
        setupToolbar();
        setupSpinners();
        loadCarTypes();
        checkEditMode();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        nameInput = findViewById(R.id.nameInput);
        brandInput = findViewById(R.id.brandInput);
        modelInput = findViewById(R.id.modelInput);
        yearInput = findViewById(R.id.yearInput);
        colorInput = findViewById(R.id.colorInput);
        licensePlateInput = findViewById(R.id.licensePlateInput);
        priceInput = findViewById(R.id.priceInput);
        seatsInput = findViewById(R.id.seatsInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        imageUrlInput = findViewById(R.id.imageUrlInput);
        typeSpinner = findViewById(R.id.typeSpinner);
        fuelSpinner = findViewById(R.id.fuelSpinner);
        transmissionSpinner = findViewById(R.id.transmissionSpinner);
        availableSwitch = findViewById(R.id.availableSwitch);
        featuredSwitch = findViewById(R.id.featuredSwitch);
        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        // Fuel types
        String[] fuelTypes = { "Petrol", "Diesel", "Electric", "Hybrid" };
        ArrayAdapter<String> fuelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, fuelTypes);
        fuelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fuelSpinner.setAdapter(fuelAdapter);

        // Transmission
        String[] transmissions = { "Automatic", "Manual" };
        ArrayAdapter<String> transAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                transmissions);
        transAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        transmissionSpinner.setAdapter(transAdapter);
    }

    private void loadCarTypes() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiHelper.URL_GET_CAR_TYPES,
                null,
                response -> {
                    try {
                        if (response.getBoolean("success")) {
                            JSONArray typesArray = response.getJSONArray("types");
                            carTypes.clear();
                            List<String> typeNames = new ArrayList<>();

                            for (int i = 0; i < typesArray.length(); i++) {
                                JSONObject typeJson = typesArray.getJSONObject(i);
                                CarType type = new CarType(
                                        typeJson.getInt("id"),
                                        typeJson.getString("name"),
                                        typeJson.optString("description", ""));
                                carTypes.add(type);
                                typeNames.add(type.getName());
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                                    android.R.layout.simple_spinner_item, typeNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            typeSpinner.setAdapter(adapter);

                            if (isEditMode) {
                                loadEditData();
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show());

        ApiHelper.getInstance(this).addToRequestQueue(request);
    }

    private void checkEditMode() {
        Intent intent = getIntent();
        carId = intent.getIntExtra("car_id", 0);
        isEditMode = carId > 0;

        if (isEditMode) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.edit_car);
            }
            deleteButton.setVisibility(View.VISIBLE);
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.add_car);
            }
            deleteButton.setVisibility(View.GONE);
        }
    }

    private void loadEditData() {
        Intent intent = getIntent();

        nameInput.setText(intent.getStringExtra("car_name"));
        brandInput.setText(intent.getStringExtra("car_brand"));
        modelInput.setText(intent.getStringExtra("car_model"));
        yearInput.setText(String.valueOf(intent.getIntExtra("car_year", 2024)));
        colorInput.setText(intent.getStringExtra("car_color"));
        licensePlateInput.setText(intent.getStringExtra("car_license"));
        priceInput.setText(String.valueOf(intent.getDoubleExtra("car_price", 0)));
        seatsInput.setText(String.valueOf(intent.getIntExtra("car_seats", 5)));
        descriptionInput.setText(intent.getStringExtra("car_description"));
        imageUrlInput.setText(intent.getStringExtra("car_image"));

        availableSwitch.setChecked(intent.getBooleanExtra("car_available", true));
        featuredSwitch.setChecked(intent.getBooleanExtra("car_featured", false));

        // Set type spinner
        int typeId = intent.getIntExtra("car_type_id", 0);
        for (int i = 0; i < carTypes.size(); i++) {
            if (carTypes.get(i).getId() == typeId) {
                typeSpinner.setSelection(i);
                break;
            }
        }

        // Set fuel type
        String fuel = intent.getStringExtra("car_fuel");
        if (fuel != null) {
            String[] fuels = { "petrol", "diesel", "electric", "hybrid" };
            for (int i = 0; i < fuels.length; i++) {
                if (fuels[i].equalsIgnoreCase(fuel)) {
                    fuelSpinner.setSelection(i);
                    break;
                }
            }
        }

        // Set transmission
        String trans = intent.getStringExtra("car_transmission");
        if (trans != null && trans.equalsIgnoreCase("manual")) {
            transmissionSpinner.setSelection(1);
        }
    }

    private void setupListeners() {
        saveButton.setOnClickListener(v -> saveCar());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void saveCar() {
        String name = nameInput.getText().toString().trim();
        String brand = brandInput.getText().toString().trim();
        String model = modelInput.getText().toString().trim();
        String yearStr = yearInput.getText().toString().trim();
        String licensePlate = licensePlateInput.getText().toString().trim();
        String priceStr = priceInput.getText().toString().trim();

        if (name.isEmpty() || brand.isEmpty() || model.isEmpty() ||
                yearStr.isEmpty() || licensePlate.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            if (isEditMode) {
                requestBody.put("id", carId);
            }
            requestBody.put("name", name);
            requestBody.put("type_id", carTypes.get(typeSpinner.getSelectedItemPosition()).getId());
            requestBody.put("brand", brand);
            requestBody.put("model", model);
            requestBody.put("year", Integer.parseInt(yearStr));
            requestBody.put("color", colorInput.getText().toString().trim());
            requestBody.put("license_plate", licensePlate);
            requestBody.put("daily_price", Double.parseDouble(priceStr));
            requestBody.put("seats", Integer.parseInt(seatsInput.getText().toString().trim()));
            requestBody.put("fuel_type", fuelSpinner.getSelectedItem().toString().toLowerCase());
            requestBody.put("transmission", transmissionSpinner.getSelectedItem().toString().toLowerCase());
            requestBody.put("description", descriptionInput.getText().toString().trim());
            requestBody.put("image_url", imageUrlInput.getText().toString().trim());
            requestBody.put("is_available", availableSwitch.isChecked() ? 1 : 0);
            requestBody.put("is_featured", featuredSwitch.isChecked() ? 1 : 0);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        String url = isEditMode ? ApiHelper.URL_UPDATE_CAR : ApiHelper.URL_ADD_CAR;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, R.string.success, Toast.LENGTH_SHORT).show();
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

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_car)
                .setMessage(R.string.confirm_delete_car)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteCar())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteCar() {
        showLoading(true);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("id", carId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiHelper.URL_DELETE_CAR,
                requestBody,
                response -> {
                    showLoading(false);
                    try {
                        if (response.getBoolean("success")) {
                            Toast.makeText(this, "Car deleted", Toast.LENGTH_SHORT).show();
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
        saveButton.setEnabled(!show);
    }
}
