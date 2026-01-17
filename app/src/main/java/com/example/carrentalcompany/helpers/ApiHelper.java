package com.example.carrentalcompany.helpers;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * Singleton class for managing Volley request queue
 */
public class ApiHelper {
    private static ApiHelper instance;
    private RequestQueue requestQueue;
    private static Context context;

    // Base URL for API - Change this to your server IP
    // Use 10.0.2.2 for Android emulator with localhost
    public static final String BASE_URL = "http://10.0.2.2/CarRentalCompany/backend/api/";

    // API Endpoints
    public static final String URL_LOGIN = BASE_URL + "auth/login.php";
    public static final String URL_REGISTER = BASE_URL + "auth/register.php";
    public static final String URL_GET_CARS = BASE_URL + "cars/get_cars.php";
    public static final String URL_GET_CAR_TYPES = BASE_URL + "cars/get_types.php";
    public static final String URL_ADD_CAR = BASE_URL + "cars/add_car.php";
    public static final String URL_UPDATE_CAR = BASE_URL + "cars/update_car.php";
    public static final String URL_DELETE_CAR = BASE_URL + "cars/delete_car.php";
    public static final String URL_GET_BOOKINGS = BASE_URL + "bookings/get_bookings.php";
    public static final String URL_CREATE_BOOKING = BASE_URL + "bookings/create_booking.php";
    public static final String URL_UPDATE_BOOKING = BASE_URL + "bookings/update_booking.php";
    public static final String URL_GET_LOCATIONS = BASE_URL + "locations/get_locations.php";
    public static final String URL_GET_WALLET = BASE_URL + "wallet/get_balance.php";
    public static final String URL_WALLET_TOPUP = BASE_URL + "wallet/topup.php";
    public static final String URL_WALLET_PAY = BASE_URL + "wallet/pay.php";
    public static final String URL_GET_USERS = BASE_URL + "users/get_users.php";
    public static final String URL_UPDATE_USER = BASE_URL + "users/update_user.php";

    private ApiHelper(Context ctx) {
        context = ctx.getApplicationContext();
        requestQueue = getRequestQueue();
    }

    public static synchronized ApiHelper getInstance(Context context) {
        if (instance == null) {
            instance = new ApiHelper(context);
        }
        return instance;
    }

    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            requestQueue = Volley.newRequestQueue(context);
        }
        return requestQueue;
    }

    public <T> void addToRequestQueue(Request<T> request) {
        getRequestQueue().add(request);
    }

    public void cancelRequests(String tag) {
        if (requestQueue != null) {
            requestQueue.cancelAll(tag);
        }
    }
}
