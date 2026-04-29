package com.example.tasknest.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.tasknest.R;
import com.example.tasknest.activities.MainActivity;
import com.example.tasknest.TaskNestApplication;

    public class TaskReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TASK_TITLE = "task_title";
    public static final String EXTRA_TASK_DESC = "task_desc";

    // No receive method

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("TaskReminderReceiver", "Alarm fired!");
        
        int taskId = intent.getIntExtra(EXTRA_TASK_ID, (int) System.currentTimeMillis());
        String title = intent.getStringExtra(EXTRA_TASK_TITLE);
        String desc = intent.getStringExtra(EXTRA_TASK_DESC);

        if (title == null) title = "Task Reminder";
        if (desc == null) desc = "You have a task due now.";

        // Debug Toast
        final String finalTitle = title;
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            android.widget.Toast.makeText(context, "Task Reminder Fired: " + finalTitle, android.widget.Toast.LENGTH_LONG).show();
        });

        // Verify permission for Android 13+
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.w("TaskReminderReceiver", "Notification permission not granted, skipping notification.");
            return;
        }

        // Create an Intent to open the app when the notification is clicked
        android.app.PendingIntent contentIntent = android.app.PendingIntent.getActivity(
                context, 
                taskId, 
                new android.content.Intent(context, MainActivity.class), 
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, TaskNestApplication.CHANNEL_ID)
                .setSmallIcon(R.drawable.logo_tasknest)
                .setContentTitle("Task Reminder: " + title)
                .setContentText(desc)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(desc)) // Support long descriptions
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setColor(ContextCompat.getColor(context, R.color.cal_accent)); // Brand color accent

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        
        try {
            notificationManager.notify(taskId, builder.build());
            Log.d("TaskReminderReceiver", "Notification triggered for task: " + taskId);
        } catch (SecurityException e) {
            Log.e("TaskReminderReceiver", "Failed to trigger notification", e);
        }
    }
}
