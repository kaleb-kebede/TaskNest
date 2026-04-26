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

public class TaskReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TASK_TITLE = "task_title";
    public static final String EXTRA_TASK_DESC = "task_desc";

    private static final String CHANNEL_ID = "task_reminders_channel";

    // No receive method

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("TaskReminderReceiver", "Alarm fired!");
        
        int taskId = intent.getIntExtra(EXTRA_TASK_ID, (int) System.currentTimeMillis());
        String title = intent.getStringExtra(EXTRA_TASK_TITLE);
        String desc = intent.getStringExtra(EXTRA_TASK_DESC);

        if (title == null) title = "Task Reminder";
        if (desc == null) desc = "You have a task due now.";

        // Verify permission for Android 13+
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.w("TaskReminderReceiver", "Notification permission not granted, skipping notification.");
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(desc)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        
        try {
            notificationManager.notify(taskId, builder.build());
            Log.d("TaskReminderReceiver", "Notification triggered for task: " + taskId);
        } catch (SecurityException e) {
            Log.e("TaskReminderReceiver", "Failed to trigger notification", e);
        }
    }
}
