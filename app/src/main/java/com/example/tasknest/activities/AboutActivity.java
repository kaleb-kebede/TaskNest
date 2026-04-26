package com.example.tasknest.activities;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tasknest.R;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        TextView textVersion = findViewById(R.id.textVersion);
        
        // Fetch version programmatically using PackageManager
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = pInfo.versionName;
            long buildNumber;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                buildNumber = pInfo.getLongVersionCode();
            } else {
                buildNumber = pInfo.versionCode;
            }
            textVersion.setText(String.format("Version %s (Build %d)", version, buildNumber));
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            textVersion.setText("Version Unknown");
        }

        findViewById(R.id.layoutPrivacyPolicy).setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://policies.google.com/privacy"));
            startActivity(browserIntent);
        });

        findViewById(R.id.layoutTerms).setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://policies.google.com/terms"));
            startActivity(browserIntent);
        });
    }
}
