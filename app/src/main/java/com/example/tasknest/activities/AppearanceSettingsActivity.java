package com.example.tasknest.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.tasknest.R;
import com.example.tasknest.TaskNestApplication;

public class AppearanceSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appearance_settings);

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        RadioGroup radioGroupTheme = findViewById(R.id.radioGroupTheme);
        SharedPreferences prefs = getSharedPreferences(TaskNestApplication.PREFS_NAME, MODE_PRIVATE);
        int currentTheme = prefs.getInt(TaskNestApplication.KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        // Set initial selection
        if (currentTheme == AppCompatDelegate.MODE_NIGHT_YES) {
            radioGroupTheme.check(R.id.radioDark);
        } else if (currentTheme == AppCompatDelegate.MODE_NIGHT_NO) {
            radioGroupTheme.check(R.id.radioLight);
        } else {
            radioGroupTheme.check(R.id.radioSystem);
        }

        // Listen for changes
        radioGroupTheme.setOnCheckedChangeListener((group, checkedId) -> {
            int newThemeMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            
            if (checkedId == R.id.radioDark) {
                newThemeMode = AppCompatDelegate.MODE_NIGHT_YES;
            } else if (checkedId == R.id.radioLight) {
                newThemeMode = AppCompatDelegate.MODE_NIGHT_NO;
            }

            // Save to SharedPreferences
            prefs.edit().putInt(TaskNestApplication.KEY_THEME, newThemeMode).apply();

            // Apply immediately
            AppCompatDelegate.setDefaultNightMode(newThemeMode);
        });
    }
}
