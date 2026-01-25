package com.example.carrentalcompany;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.carrentalcompany.helpers.SessionManager;

// Splash Screen Activity
// Displays App Logo And Decides Which Screen To Open
public class WelcomeActivity extends AppCompatActivity {

    // Splash Screen Delay Time (2 Seconds)
    private static final int SPLASH_DELAY = 2000;

    // Session Manager To Check Login Status
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Call Parent Oncreate Method
        super.onCreate(savedInstanceState);

        // Set Splash Screen Layout
        setContentView(R.layout.activity_welcome);

        // Initialize Session Manager
        sessionManager = new SessionManager(this);

        // Create Handler To Delay Navigation
        Handler handler = new Handler();

        // Delay For SPLASH_DELAY Then Navigate
        handler.postDelayed(new Runnable() {

            @Override
            public void run() {

                navigateToNextScreen();
            }

        }, SPLASH_DELAY);
    }

    // Decide Which Screen To Open After Splash
    private void navigateToNextScreen() {

        // Intent Object For Navigation
        Intent intent;

        // Check If User Is Logged In
        if (sessionManager.isLoggedIn()) {

            // Get User Role From Session
            String role = sessionManager.getRole();

            // Navigate Based On User Role
            if (role.equals("manager")) {

                // Open Manager Dashboard
                intent = new Intent(WelcomeActivity.this, ManagerDashboardActivity.class);
            }
            else if (role.equals("employee")) {

                // Open Employee Dashboard
                intent = new Intent(WelcomeActivity.this, EmployeeDashboardActivity.class);
            }
            else {

                // Open Customer Home Screen
                intent = new Intent(WelcomeActivity.this, CustomerHomeActivity.class);
            }
        }
        else {

            // User Not Logged In, Go To Login Screen
            intent = new Intent(WelcomeActivity.this, MainActivity.class);
        }

        // Start Selected Activity
        startActivity(intent);

        // Close Splash Screen
        finish();
    }
}