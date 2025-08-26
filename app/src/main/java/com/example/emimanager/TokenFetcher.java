package com.example.emimanager;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.util.Log;
import com.google.firebase.messaging.FirebaseMessaging;
public class TokenFetcher {

    private static final String TAG = "FCMTOKEN";
    private static final int INITIAL_DELAY = 2000; // 2 seconds
    private static final int MAX_ATTEMPTS = 10;
    private int retryCount = 0;
    private final Handler handler = new Handler();
    private final Context context;

    public TokenFetcher(Context context) {
        this.context = context;
    }

    public void fetchToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.w(TAG, "Fetching FCM token failed", task.getException());
                retryFetchToken();
                return;
            }
            String token = task.getResult();
            SharedPreferences sp = context.getSharedPreferences("my_token", Context.MODE_PRIVATE);
            sp.edit().putString("token", token).apply();
            Log.d(TAG, "FCM Token: " + token);
            onTokenGenerated(token);
        });
    }

    private void retryFetchToken() {
        if (retryCount < MAX_ATTEMPTS) {
            retryCount++;
            int delay = (int) (INITIAL_DELAY * Math.pow(2, retryCount - 1));
            Log.w(TAG, "Retrying to fetch FCM token... Attempt " + retryCount + " in " + delay + "ms");
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    fetchToken();
                }
            }, delay);
        }
        else {
            Log.e(TAG, "Failed to fetch FCM token after " + MAX_ATTEMPTS + " attempts");
            onTokenGenerationFailed();
        }
    }

    private void onTokenGenerated(String token) {
        Log.i(TAG, "Token successfully generated: " + token);
    }

    private void onTokenGenerationFailed() {
        Log.e(TAG, "Unable to generate FCM token");
    }
}

