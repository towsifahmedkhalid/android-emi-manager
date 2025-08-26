package com.example.emimanager;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);
        LinearLayout linearLayout = findViewById(R.id.linearLayoutContainer);

        SharedPreferences sp = getSharedPreferences("details", Context.MODE_PRIVATE);

        String customerName = sp.getString("customerName", "");
        String customerMobile = sp.getString("customerMobile", "");
        String customerAddress = sp.getString("customerAddress", "");
        long customerNid = sp.getLong("customerNid", 0);
        String brand = sp.getString("brand", "");
        String model = sp.getString("model", "");
        String color = sp.getString("color", "");
        int totalPayment = sp.getInt("totalPayment", 0);
        int totalDue = sp.getInt("totalDue", 0);
        String lockStatus = sp.getString("lockStatus", "");
        String nextPaymentDate = sp.getString("nextPaymentDate", "");
        int nextPaymentAmount = sp.getInt("nextPaymentAmount", 0);

        addTextView(linearLayout, "Customer Name: " + customerName);
        addTextView(linearLayout, "Mobile Number: " + customerMobile);
        addTextView(linearLayout, "Address: " + customerAddress);
        addTextView(linearLayout, "NID: " + customerNid);
        addTextView(linearLayout, "Brand: " + brand);
        addTextView(linearLayout, "Model: " + model);
        addTextView(linearLayout, "Color: " + color);
        addTextView(linearLayout, "Total Payment: " + totalPayment);
        addTextView(linearLayout, "Total Due: " + totalDue);
        addTextView(linearLayout, "Lock Status: " + lockStatus);
        addTextView(linearLayout, "Next Payment Date: " + nextPaymentDate);
        addTextView(linearLayout, "Next Payment Amount: " + nextPaymentAmount);

        // Start the foreground service
        Intent serviceIntent = new Intent(this, LocationService.class);
        startService(serviceIntent);

    }

    private void addTextView(LinearLayout linearLayout, String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(16);
        textView.setTypeface(null, Typeface.BOLD);


        // Set margins
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, // Width
                LinearLayout.LayoutParams.WRAP_CONTENT  // Height
        );
        layoutParams.setMargins(10, 5, 10, 5);
        textView.setLayoutParams(layoutParams);
        textView.setPadding(0, 5, 0, 5);

        linearLayout.addView(textView);
    }
}

 // The below code is likely to update the page automatically as soon as the

//package com.example.emimanager;
//
//import android.content.BroadcastReceiver;
//import android.content.Context;
//import android.content.Intent;
//import android.content.IntentFilter;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import androidx.appcompat.app.AppCompatActivity;
//
//public class HomeScreenActivity extends AppCompatActivity {
//
//    private LinearLayout linearLayout;
//    private BroadcastReceiver locationUpdateReceiver;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_home_screen);
//
//        linearLayout = findViewById(R.id.linearLayoutContainer);
//
//        // Load initial data from SharedPreferences
//        loadAndDisplayData();
//
//        // Start the service
//        Intent serviceIntent = new Intent(this, LocationService.class);
//        startService(serviceIntent);
//
//        // Define the BroadcastReceiver
//        locationUpdateReceiver = new BroadcastReceiver() {
//            @Override
//            public void onReceive(Context context, Intent intent) {
//                if (intent != null && "com.example.locationappnew.LOCATION_UPDATE".equals(intent.getAction())) {
//                    // Get data from the broadcast
//                    double latitude = intent.getDoubleExtra("latitude", 0.0);
//                    double longitude = intent.getDoubleExtra("longitude", 0.0);
//                    String address = intent.getStringExtra("address");
//
//                    // Save data to SharedPreferences for persistence
//                    SharedPreferences sp = getSharedPreferences("location_data", Context.MODE_PRIVATE);
//                    SharedPreferences.Editor editor = sp.edit();
//                    editor.putString("latitude", String.valueOf(latitude));
//                    editor.putString("longitude", String.valueOf(longitude));
//                    editor.putString("address", address);
//                    editor.apply();
//
//                    // Refresh the UI
//                    loadAndDisplayData();
//                }
//            }
//        };
//
//        // Register the BroadcastReceiver
//        IntentFilter filter = new IntentFilter("com.example.locationappnew.LOCATION_UPDATE");
//        registerReceiver(locationUpdateReceiver, filter);
//    }
//
//    private void loadAndDisplayData() {
//        // Clear old views
//        linearLayout.removeAllViews();
//
//        // Retrieve data from SharedPreferences
//        SharedPreferences sp = getSharedPreferences("details", Context.MODE_PRIVATE);
//        String customerName = sp.getString("customerName", "");
//        String customerMobile = sp.getString("customerMobile", "");
//        String customerAddress = sp.getString("customerAddress", "");
//        long customerNid = sp.getLong("customerNid", 0);
//        String brand = sp.getString("brand", "");
//        String model = sp.getString("model", "");
//        String color = sp.getString("color", "");
//        int totalPayment = sp.getInt("totalPayment", 0);
//        int totalDue = sp.getInt("totalDue", 0);
//        String lockStatus = sp.getString("lockStatus", "");
//        String nextPaymentDate = sp.getString("nextPaymentDate", "");
//        int nextPaymentAmount = sp.getInt("nextPaymentAmount", 0);
//
//        // Add updated data to the UI
//        addTextView(linearLayout, "Customer Name: " + customerName);
//        addTextView(linearLayout, "Mobile Number: " + customerMobile);
//        addTextView(linearLayout, "Address: " + customerAddress);
//        addTextView(linearLayout, "NID: " + customerNid);
//        addTextView(linearLayout, "Brand: " + brand);
//        addTextView(linearLayout, "Model: " + model);
//        addTextView(linearLayout, "Color: " + color);
//        addTextView(linearLayout, "Total Payment: " + totalPayment);
//        addTextView(linearLayout, "Total Due: " + totalDue);
//        addTextView(linearLayout, "Lock Status: " + lockStatus);
//        addTextView(linearLayout, "Next Payment Date: " + nextPaymentDate);
//        addTextView(linearLayout, "Next Payment Amount: " + nextPaymentAmount);
//
//        // Load location data from SharedPreferences
//        SharedPreferences spLocation = getSharedPreferences("location_data", Context.MODE_PRIVATE);
//        String latitude = spLocation.getString("latitude", "N/A");
//        String longitude = spLocation.getString("longitude", "N/A");
//        String address = spLocation.getString("address", "N/A");
//
//        addTextView(linearLayout, "Latitude: " + latitude);
//        addTextView(linearLayout, "Longitude: " + longitude);
//        addTextView(linearLayout, "Address: " + address);
//    }
//
//    private void addTextView(LinearLayout linearLayout, String text) {
//        TextView textView = new TextView(this);
//        textView.setText(text);
//        textView.setTextSize(16);
//        linearLayout.addView(textView);
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        // Unregister the BroadcastReceiver
//        if (locationUpdateReceiver != null) {
//            unregisterReceiver(locationUpdateReceiver);
//        }
//    }
//}
