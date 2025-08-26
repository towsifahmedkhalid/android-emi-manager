package com.example.emimanager;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private String imei = "";
    private String token = "";
    private final static int REQUEST_CODE = 100;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestPermissions();

        // Register the BroadcastReceiver to listen for location updates
        registerReceiver(locationReceiver, new IntentFilter("com.example.locationappnew.LOCATION_UPDATE"), Context.RECEIVER_EXPORTED);

        startLocationService();

        checkExistence();

        Button btnScan = findViewById(R.id.btnScan);

        TokenFetcher tokenFetcher =new TokenFetcher(getApplicationContext());
        tokenFetcher.fetchToken();

        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isInternetAvailable()) {
                    scanCode();
                    SharedPreferences sp = getSharedPreferences("my_token", MODE_PRIVATE);
                    token = sp.getString("token", "");
                } else {
                    AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                    builder.setTitle("No Internet")
                            .setMessage("Please connect to the internet in order to proceed.")
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    dialog.dismiss();
                                }
                            })
                            .setCancelable(false)
                            .show();
                }
            }
        });

    }

    // Method to check if internet is available
    private boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }
    private void scanCode() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("Volume up to flash on");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CaptureAct.class);
        barLauncher.launch(options);
    }

    ActivityResultLauncher<ScanOptions> barLauncher = registerForActivityResult(new ScanContract(), result-> {
        if(result.getContents() != null) {
            imei = result.getContents();
            Log.d("MainImei", imei);
            getApi(imei, token);
        }
    });

    private void getApi(String imei, String token) {

        SharedPreferences sp3 = getSharedPreferences("location_data", Context.MODE_PRIVATE);
        String lat = sp3.getString("latitude", "0.0");
        String lon = sp3.getString("longitude", "0.0");
        String address = sp3.getString("address", "Unknown");

        //Starting API call
        RequestModel model = new RequestModel(imei, token, address, lat, lon);
        Call<ResponseModel> call= RetrofitController.getInstance()
                .getapi()
                .getDeviceList(model);

        call.enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
                Log.d("API_RESPONSE", "First Api response successful");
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

                        // Update login status
                        SharedPreferences sp2 = getSharedPreferences("saved_login", Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor2 = sp2.edit();
                        editor2.putBoolean("login", true);
                        editor2.apply();

                        // Navigate to HomeScreenActivity
                        Toast.makeText(getApplicationContext(), "Success", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, HomeScreenActivity.class);
                        startActivity(intent);
                        finish();
                    }
                    else {
                        Log.e("API_RESPONSE", "DeviceInfo is null");
                        Toast.makeText(getApplicationContext(), "Failed to fetch device info", Toast.LENGTH_SHORT).show();
                    }
                }
                else {
                    Log.e("API_RESPONSE", "Response unsuccessful");
                    Toast.makeText(getApplicationContext(), "Failed to fetch response", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable throwable) {
                Log.e("API_FAILURE", "Failed to fetch response: " + throwable.getMessage());
                Toast.makeText(getApplicationContext(), "API request failed: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }

    private void checkExistence(){
        SharedPreferences sp2 = getSharedPreferences("saved_login", Context.MODE_PRIVATE);
        boolean isLoggedIn = sp2.getBoolean("login", false);
        if(isLoggedIn){
            startActivity(new Intent(getApplicationContext(), HomeScreenActivity.class));
            finish();
        }
    }

    // LOCATION TRACK SECTION
    private void startLocationService() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission is required", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent serviceIntent = new Intent(this, LocationService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            }
            else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private final BroadcastReceiver locationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {


            double longitude = intent.getDoubleExtra("longitude", 0.0);
            String lon = String.valueOf(longitude);
            Log.d("Blah", "BlahLong: " + lon);

            double latitude = intent.getDoubleExtra("latitude", 0.0);
            String lat = String.valueOf(latitude);
            Log.d("Blah", "BlahLat: " + lat);

            String address = intent.getStringExtra("address");
            Log.d("Blah", "BlahAdd: " + address);

            SharedPreferences sp3 = getSharedPreferences("location_data", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sp3.edit();
            editor.putString("latitude", lat);
            editor.putString("longitude", lon);
            editor.putString("address", address);
            editor.apply();

        }
    };

}