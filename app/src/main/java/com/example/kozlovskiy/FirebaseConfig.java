package com.example.kozlovskiy;

import android.content.Context;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.FirebaseDatabase;

public final class FirebaseConfig {
    public static final String API_KEY = "AIzaSyA98BXH1hDuVNL5sn_mnEHHLeWK4BvC6bI";
    public static final String APPLICATION_ID = "1:853158165193:android:d5c42ea9019b0e97156b18";
    public static final String PROJECT_ID = "pr192-9471a";
    public static final String DATABASE_URL = "https://pr192-9471a-default-rtdb.europe-west1.firebasedatabase.app/";

    private static boolean configured;

    private FirebaseConfig() { }

    public static boolean initialize(Context context) {
        if (configured) return true;
        if (DATABASE_URL.startsWith("PASTE_")) return false;
        try {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setApiKey(API_KEY)
                    .setApplicationId(APPLICATION_ID)
                    .setProjectId(PROJECT_ID)
                    .setDatabaseUrl(DATABASE_URL)
                    .build();
            FirebaseApp app = FirebaseApp.getApps(context).isEmpty()
                    ? FirebaseApp.initializeApp(context, options)
                    : FirebaseApp.getInstance();
            FirebaseDatabase.getInstance(app).setPersistenceEnabled(true);
            configured = true;
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    public static boolean isConfigured() {
        return configured;
    }
}
