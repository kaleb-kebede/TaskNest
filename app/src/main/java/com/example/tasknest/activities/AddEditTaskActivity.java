package com.example.tasknest.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.tasknest.R;
import com.example.tasknest.models.Task;
import com.example.tasknest.viewmodels.TaskViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {
    private EditText editTextTitle, editTextDescription, editTextAddTag;
    private TextView textViewDateSelected, textViewTimeSelected, textViewPageTitle;
    private DatePicker datePickerInline;
    private TimePicker timePickerInline;
    private LinearLayout priorityLow, priorityMed, priorityHigh;
    private ChipGroup chipGroupCategories;
    private ImageView buttonDelete;
    
    private String selectedPriority = "Medium";
    private Calendar selectedCalendar = Calendar.getInstance();
    private TaskViewModel taskViewModel;
    private int taskId = -1;
    private Task existingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        initViews();
        setupPickers();
        setupPrioritySelection();
        setupCategoryTags();
        
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        // Check for pre-filled date (useful for calendar quick-add)
        if (getIntent().hasExtra("INITIAL_DATE")) {
            long initialDate = getIntent().getLongExtra("INITIAL_DATE", -1);
            if (initialDate != -1) {
                selectedCalendar.setTimeInMillis(initialDate);
                updateDateText();
                // Update the date picker as well
                datePickerInline.updateDate(
                    selectedCalendar.get(Calendar.YEAR),
                    selectedCalendar.get(Calendar.MONTH),
                    selectedCalendar.get(Calendar.DAY_OF_MONTH)
                );
            }
        }

        // Check for edit mode
        if (getIntent().hasExtra("TASK_ID")) {
            taskId = getIntent().getIntExtra("TASK_ID", -1);
            loadTaskData();
        }

        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());
        findViewById(R.id.buttonCancel).setOnClickListener(v -> finish());
        findViewById(R.id.buttonSave).setOnClickListener(v -> saveTask());
        buttonDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void initViews() {
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextAddTag = findViewById(R.id.editTextAddTag);
        textViewDateSelected = findViewById(R.id.textViewDateSelected);
        textViewTimeSelected = findViewById(R.id.textViewTimeSelected);
        textViewPageTitle = findViewById(R.id.textViewPageTitle);
        datePickerInline = findViewById(R.id.datePickerInline);
        timePickerInline = findViewById(R.id.timePickerInline);
        priorityLow = findViewById(R.id.priorityLow);
        priorityMed = findViewById(R.id.priorityMed);
        priorityHigh = findViewById(R.id.priorityHigh);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        buttonDelete = findViewById(R.id.buttonDelete);
    }

    private void loadTaskData() {
        textViewPageTitle.setText("Edit Task");
        buttonDelete.setVisibility(View.VISIBLE);
        
        taskViewModel.getTaskById(taskId).observe(this, task -> {
            if (task != null && existingTask == null) { // Only load once to prevent overwriting user changes during edit
                existingTask = task;
                editTextTitle.setText(task.getTitle());
                editTextDescription.setText(task.getDescription());
                selectedCalendar.setTimeInMillis(task.getDueDate());
                updateDateText();
                textViewTimeSelected.setText(task.getDueTime()); // Assuming we don't need to parse for the picker yet
                selectPriority(task.getPriority());
                
                // Load tags
                chipGroupCategories.removeAllViews();
                if (task.getCategory() != null && !task.getCategory().isEmpty()) {
                    String[] tags = task.getCategory().split(", ");
                    for (String tag : tags) addChip(tag);
                }
            }
        });
    }

    private void setupPickers() {
        findViewById(R.id.layoutDatePickerHeader).setOnClickListener(v -> {
            boolean visible = datePickerInline.getVisibility() == View.VISIBLE;
            datePickerInline.setVisibility(visible ? View.GONE : View.VISIBLE);
            timePickerInline.setVisibility(View.GONE);
        });

        findViewById(R.id.layoutTimePickerHeader).setOnClickListener(v -> {
            boolean visible = timePickerInline.getVisibility() == View.VISIBLE;
            timePickerInline.setVisibility(visible ? View.GONE : View.VISIBLE);
            datePickerInline.setVisibility(View.GONE);
        });

        datePickerInline.init(selectedCalendar.get(Calendar.YEAR), 
                selectedCalendar.get(Calendar.MONTH), 
                selectedCalendar.get(Calendar.DAY_OF_MONTH), 
                (view, year, monthOfYear, dayOfMonth) -> {
                    selectedCalendar.set(year, monthOfYear, dayOfMonth);
                    updateDateText();
                });

        timePickerInline.setOnTimeChangedListener((view, hourOfDay, minute) -> {
            selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedCalendar.set(Calendar.MINUTE, minute);
            updateTimeText();
        });
        
        updateDateText();
        updateTimeText();
    }

    private void updateDateText() {
        String dateStr = String.format(Locale.getDefault(), "%02d/%02d/%d", 
                selectedCalendar.get(Calendar.MONTH) + 1, 
                selectedCalendar.get(Calendar.DAY_OF_MONTH), 
                selectedCalendar.get(Calendar.YEAR));
        textViewDateSelected.setText(dateStr);
    }

    private void updateTimeText() {
        int hour = selectedCalendar.get(Calendar.HOUR_OF_DAY);
        int minute = selectedCalendar.get(Calendar.MINUTE);
        String amPm = hour >= 12 ? "PM" : "AM";
        int displayHour = hour > 12 ? hour - 12 : (hour == 0 ? 12 : hour);
        textViewTimeSelected.setText(String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm));
    }

    private void setupPrioritySelection() {
        priorityLow.setOnClickListener(v -> selectPriority("Low"));
        priorityMed.setOnClickListener(v -> selectPriority("Medium"));
        priorityHigh.setOnClickListener(v -> selectPriority("High"));
        selectPriority("Medium");
    }

    private void selectPriority(String p) {
        selectedPriority = p;
        priorityLow.setSelected("Low".equals(p));
        priorityMed.setSelected("Medium".equals(p));
        priorityHigh.setSelected("High".equals(p));
    }

    private void setupCategoryTags() {
        editTextAddTag.setOnEditorActionListener((v, actionId, event) -> {
            String tag = editTextAddTag.getText().toString().trim();
            if (!tag.isEmpty()) {
                addChip(tag);
                editTextAddTag.setText("");
            }
            return true;
        });
    }

    private void addChip(String text) {
        Chip chip = new Chip(this);
        chip.setText(text);
        chip.setCloseIconVisible(true);
        chip.setChipBackgroundColorResource(R.color.task_bg_work);
        chip.setTextColor(getColor(R.color.cal_accent));
        chip.setOnCloseIconClickListener(v -> chipGroupCategories.removeView(chip));
        chipGroupCategories.addView(chip);
    }

    private void saveTask() {
        String title = editTextTitle.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder categories = new StringBuilder();
        for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupCategories.getChildAt(i);
            categories.append(chip.getText().toString());
            if (i < chipGroupCategories.getChildCount() - 1) categories.append(", ");
        }

        if (taskId == -1) {
            // Professional precision: zero out seconds and milliseconds
            selectedCalendar.set(Calendar.SECOND, 0);
            selectedCalendar.set(Calendar.MILLISECOND, 0);

            Task newTask = new Task(title, description, selectedCalendar.getTimeInMillis(), 
                    textViewTimeSelected.getText().toString(), selectedPriority, 
                    categories.toString(), false);
            taskViewModel.insert(newTask);
            // Since we don't have the auto-generated DB ID instantly, generate a unique ID for the alarm
            int generatedId = (int) (System.currentTimeMillis() & 0xfffffff); 
            scheduleNotification(generatedId, title, description, selectedCalendar.getTimeInMillis());
            Toast.makeText(this, "Task Created!", Toast.LENGTH_SHORT).show();
        } else {
            existingTask.setId(taskId); // Ensure ID is preserved
            // Professional precision: zero out seconds and milliseconds
            selectedCalendar.set(Calendar.SECOND, 0);
            selectedCalendar.set(Calendar.MILLISECOND, 0);

            Task updatedTask = new Task(title, description, selectedCalendar.getTimeInMillis(), 
                    textViewTimeSelected.getText().toString(), selectedPriority, 
                    categories.toString(), existingTask.isCompleted());
            updatedTask.setId(taskId);
            taskViewModel.update(updatedTask);
            scheduleNotification(taskId, title, description, selectedCalendar.getTimeInMillis());
            Toast.makeText(this, "Task Updated!", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void scheduleNotification(int notificationId, String title, String desc, long timeInMillis) {
        // Check if reminders are enabled
        android.content.SharedPreferences prefs = getSharedPreferences(com.example.tasknest.TaskNestApplication.PREFS_NAME, MODE_PRIVATE);
        boolean remindersEnabled = prefs.getBoolean("notif_reminders", true);
        if (!remindersEnabled) return;

        // Robustness: If the time is in the past (common when zeroing seconds for current minute),
        // adjust to the next minute or handle gracefully.
        long now = System.currentTimeMillis();
        if (timeInMillis <= now) {
            android.util.Log.w("AddEditTaskActivity", "Time is in the past, adjusting to future...");
            // If it's the current minute, we can't really "fix" it easily without moving to next minute
            // but for now, let's just return to avoid past alarms which don't fire on some OS versions.
            // Or better: add 1 minute if it's within the current minute.
            if (now - timeInMillis < 60000) {
                timeInMillis += 60000;
            } else {
                android.util.Log.e("AddEditTaskActivity", "Target time is too far in the past. Skipping alarm.");
                return;
            }
        }

        android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);
        Intent intent = new Intent(this, com.example.tasknest.receivers.TaskReminderReceiver.class);
        intent.putExtra(com.example.tasknest.receivers.TaskReminderReceiver.EXTRA_TASK_ID, notificationId);
        intent.putExtra(com.example.tasknest.receivers.TaskReminderReceiver.EXTRA_TASK_TITLE, title);
        intent.putExtra(com.example.tasknest.receivers.TaskReminderReceiver.EXTRA_TASK_DESC, desc);

        int flags = android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE;
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(this, notificationId, intent, flags);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    showExactAlarmPermissionDialog();
                    return;
                }
            }
            
            // Pro-level reliability: Use setAlarmClock for exact delivery even in Doze mode
            android.app.AlarmManager.AlarmClockInfo alarmClockInfo = new android.app.AlarmManager.AlarmClockInfo(timeInMillis, pendingIntent);
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent);
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        } else {
            alarmManager.setExact(android.app.AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        }
        android.util.Log.d("AddEditTaskActivity", "Scheduled professional alarm for " + timeInMillis + " (ID: " + notificationId + ")");
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task? This action cannot be undone.")
            .setPositiveButton("DELETE", (dialog, which) -> {
                taskViewModel.delete(existingTask);
                Toast.makeText(this, "Task Deleted", Toast.LENGTH_SHORT).show();
                finish();
            })
            .setNegativeButton("CANCEL", null)
            .show();
    }

    private void showExactAlarmPermissionDialog() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Exact Reminders Required")
                .setMessage("To ensure your reminders pop up at the exact time you set, TaskNest needs the 'Alarms & Reminders' permission.")
                .setPositiveButton("GO TO SETTINGS", (dialog, which) -> {
                    Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(intent);
                })
                .setNegativeButton("NOT NOW", null)
                .show();
        }
    }
}
