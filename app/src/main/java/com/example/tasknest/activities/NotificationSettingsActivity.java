package com.example.tasknest.activities;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.tasknest.R;
import com.example.tasknest.TaskNestApplication;

public class NotificationSettingsActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "task_reminders_channel";
    private static final int PERMISSION_REQUEST_CODE = 101;

    private static final String KEY_PUSH = "notif_push";
    private static final String KEY_EMAIL = "notif_email";
    private static final String KEY_REMINDERS = "notif_reminders";

    private SwitchCompat switchPush;
    private SwitchCompat switchEmail;
    private SwitchCompat switchTaskReminders;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_settings);

        createNotificationChannel();

        prefs = getSharedPreferences(TaskNestApplication.PREFS_NAME, MODE_PRIVATE);

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        switchPush = findViewById(R.id.switchPush);
        switchEmail = findViewById(R.id.switchEmail);
        switchTaskReminders = findViewById(R.id.switchTaskReminders);

        // Load saved states
        switchPush.setChecked(prefs.getBoolean(KEY_PUSH, true));
        switchEmail.setChecked(prefs.getBoolean(KEY_EMAIL, false));
        switchTaskReminders.setChecked(prefs.getBoolean(KEY_REMINDERS, true));

        // Listeners
        switchPush.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_PUSH, isChecked).apply();
            if (isChecked) checkPermissionsAndNotify();
        });

        switchEmail.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_EMAIL, isChecked).apply();
        });

        switchTaskReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_REMINDERS, isChecked).apply();
            if (isChecked) checkPermissionsAndNotify();
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Task Reminders";
            String description = "Channel for TaskNest reminders and updates";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void checkPermissionsAndNotify() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
                return;
            }
        }
        sendTestNotification();
    }

    private void sendTestNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("TaskNest")
                .setContentText("Success! Notifications are active")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        
        try {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied for notifications", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendTestNotification();
            } else {
                Toast.makeText(this, "Notification permission is required for alerts.", Toast.LENGTH_SHORT).show();
                // Optionally turn the switch back off if permission denied, but per instructions we just request it.
            }
        }
    }
}
