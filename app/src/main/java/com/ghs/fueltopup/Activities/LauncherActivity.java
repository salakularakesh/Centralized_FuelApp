package com.ghs.fueltopup.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class LauncherActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences preferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        String lastOpenedActivity = preferences.getString("last_opened_activity", null);

        if (lastOpenedActivity != null) {
            try {
                Class<?> clazz = Class.forName(lastOpenedActivity);
                Intent intent = new Intent(this, clazz);
                startActivity(intent);
                finish();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
                // Handle the exception
            }
        } else {
            // No previous activity, start the default activity
            Intent intent = new Intent(this, RegistrationActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
