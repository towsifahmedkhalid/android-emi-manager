package com.example.emimanager;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocationService extends Service {

    private static final String CHANNEL_ID = "LocationServiceChannel";
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Handler handler;
    private Runnable locationLogger;

    @Override
    public void onCreate() {
        super.onCreate();

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        handler = new Handler();

        // Define the logging task
        locationLogger = new Runnable() {
            @Override
            public void run() {

                SharedPreferences sp = getSharedPreferences("details", Context.MODE_PRIVATE);
                String imei = sp.getString("imei", "");
                int hitApiAfterMinutes = sp.getInt("hitApiAfterMinutes", 1); //default 1 minute

                if (!imei.isEmpty()) {
                    if (hitApiAfterMinutes != 1) {
                        int INTERVAL = hitApiAfterMinutes * 60 * 1000;
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                Log.d("HIT_INTERVAL", String.valueOf(INTERVAL));
                                logLocation();
                                getLocationApi();
                                checkPaymentAndLock();
                                handler.postDelayed(this, INTERVAL);
                            }
                        }, INTERVAL);
                    }
                }

                else {
                    int INTERVAL = 30 * 1000;
                    handler.postDelayed(this, INTERVAL);
                    Log.d("CUSTOM_INTERVAL", String.valueOf(+INTERVAL));
                    logLocation();
                }

            }
        };

        handler.post(locationLogger);

        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Location Service")
                .setContentText("Logging location every 30 seconds")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .build();
        startForeground(1, notification);
    }

    private void logLocation() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {

                if (location != null) {

                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    String addressText = "Unknown Address";

                    // Use Geocoder to fetch the address
                    try {
                        Geocoder geocoder = new Geocoder(LocationService.this, Locale.getDefault());
                        List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
                        if (addresses != null && !addresses.isEmpty()) {
                            addressText = addresses.get(0).getAddressLine(0);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    // Log the data
                    Log.d("LocationService", "Latitude: " + latitude + ", Longitude: " + longitude);
                    Log.d("LocationService", "Address: " + addressText);

//                     Send data to MainActivity
                    sendLocationToActivity(longitude, latitude, addressText);
                }

            }
        });
    }

    private void sendLocationToActivity(double longitude, double latitude, String addressText) {
        Intent broadcastIntent = new Intent("com.example.locationappnew.LOCATION_UPDATE");
        broadcastIntent.putExtra("longitude", longitude);
        broadcastIntent.putExtra("latitude", latitude);
        broadcastIntent.putExtra("address", addressText);
        sendBroadcast(broadcastIntent);

    }

    //Second Api
    private void getLocationApi () {

        SharedPreferences sp3 = getSharedPreferences("location_data", Context.MODE_PRIVATE);
        String lat = sp3.getString("latitude", "0.0");
        String lon = sp3.getString("longitude", "0.0");
        String address = sp3.getString("address", "Unknown");

        SharedPreferences sp = getSharedPreferences("details", Context.MODE_PRIVATE);

        String imei = sp.getString("imei", "");


        //Timed Api call
        LocationRequestModel locationRequestModel = new LocationRequestModel(imei, address, lat, lon);
        Call<ResponseModel> locationCall = RetrofitController.getInstance()
                .getapi()
                .getLocationList(locationRequestModel);

        locationCall.enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
                Log.d("LOCATION_API_RESPONSE", "Location response successful");
                if (response.isSuccessful() && response.body() != null) {
                    ResponseModel responseFromApi = response.body();

                    if (responseFromApi.getDevice_info() != null) {

                        // Extract data from the response
                        String customerName = responseFromApi.getDevice_info().getCustomer_name();
                        String customerMobile = responseFromApi.getDevice_info().getCustomer_mobile();
                        String customerAddress = responseFromApi.getDevice_info().getCustomer_address();
                        long customerNid = responseFromApi.getDevice_info().getCustomer_nid();
                        String brand = responseFromApi.getDevice_info().getBrand();
                        String model = responseFromApi.getDevice_info().getModel();
                        String color = responseFromApi.getDevice_info().getColor();
                        int totalPayment = responseFromApi.getDevice_info().getTotal_payment();
                        int totalDue = responseFromApi.getDevice_info().getTotal_due();
                        String lockStatus = responseFromApi.getDevice_info().getLock_status();
                        String nextPaymentDate = responseFromApi.getDevice_info().getNext_payment_date();
                        int nextPaymentAmount = responseFromApi.getDevice_info().getNext_payment_amount();
                        int hitApiAfterMinutes = responseFromApi.getDevice_info().getHit_api_after_minutes();
                        String imei = responseFromApi.getDevice_info().getImei_1();

                        // Save data to SharedPreferences
                        SharedPreferences sp = getSharedPreferences("details", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putString("customerName", customerName != null ? customerName : "N/A");
                        editor.putString("customerMobile", customerMobile != null ? customerMobile : "N/A");
                        editor.putString("customerAddress", customerAddress != null ? customerAddress : "N/A");
                        editor.putLong("customerNid", customerNid);
                        editor.putString("brand", brand != null ? brand : "N/A");
                        editor.putString("model", model != null ? model : "N/A");
                        editor.putString("color", color != null ? color : "N/A");
                        editor.putInt("totalPayment", totalPayment);
                        editor.putInt("totalDue", totalDue);
                        editor.putString("lockStatus", lockStatus != null ? lockStatus : "N/A");
                        editor.putString("nextPaymentDate", nextPaymentDate != null ? nextPaymentDate : "N/A");
                        editor.putInt("nextPaymentAmount", nextPaymentAmount);
                        editor.putInt("hitApiAfterMinutes", hitApiAfterMinutes);
                        editor.putString("imei", imei != null ? imei : "N/A");
                        editor.apply();

                    }
                }
                else {
                    Log.e("LOCATION_API_RESPONSE", "Location response unsuccessful");
                    Toast.makeText(getApplicationContext(), "Failed to fetch location info", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable throwable) {
                Log.e("LOCATION_API_FAILURE", "Location API request failed: " + throwable.getMessage());
                Toast.makeText(getApplicationContext(), "Location API request failed: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    //Payment Checker
    private void checkPaymentAndLock() {

        String currentDate = getCurrentDate();
        Log.d("PAYMENT_CHECK", "Current Date: " + currentDate);


        SharedPreferences sp = getSharedPreferences("details", Context.MODE_PRIVATE);

        String lockStatus = sp.getString("lockStatus", "");
        String nextPaymentDate = sp.getString("nextPaymentDate", "");
        int nextPaymentAmount = sp.getInt("nextPaymentAmount", 0);

        if (lockStatus.equals("lock")) {
            lockDevice();
        }

        if (nextPaymentAmount > 0) {
            if (currentDate.compareTo(nextPaymentDate) > 0) {
                lockDevice();
            }
            else {
                Log.d("PAYMENT_CHECK", "Payment date not exceeded.");
            }
        }

        else {
            Log.d("PAYMENT_CHECK", "No pending payment.");
        }

    }
    private String getCurrentDate() {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(Calendar.getInstance().getTime());
    }
    private void lockDevice() {
        Log.d("DEVICE_LOCK", "Device locked.");
    }


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY; // Ensures the service keeps running
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(locationLogger);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Location Logging Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }
}

