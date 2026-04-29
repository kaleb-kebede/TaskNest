package com.example.tasknest.activities;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.adapters.TaskAdapter;
import com.example.tasknest.models.Task;
import com.example.tasknest.viewmodels.TaskViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TaskViewModel taskViewModel;
    private TaskAdapter adapter;

    // Views
    private TextView textViewGreeting;
    private TextView textViewTodayDate;
    private TextView textViewMonthYear;
    private TextView textViewProgressPercent;
    private TextView textViewProgressSubtitle;
    private TextView textViewProgressCompleted;
    private TextView textViewTasksRemaining;
    private TextView textViewStatToday;
    private TextView textViewStatCompleted;
    private TextView textViewStatStreak;
    private ProgressBar progressBarDaily;

    // Focus Nest views
    private View focusNestCard;
    private TextView textViewFocusTitle;
    private TextView textViewFocusCategory;
    private TextView textViewFocusDueTime;
    private TextView btnMarkDone;

    // Empty state
    private View layoutEmptyState;
    private TextView btnEmptyAddTask;

    private Task focusTask = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupHeader();
        setupWeeklyStrip();
        setupTaskList();
        setupBottomNavigation();
        observeTasks();
        checkPermissions();
    }

    private void checkPermissions() {
        // Notification permission for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) 
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this, 
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1001);
            }
        }

        // Exact alarm permission for Android 12+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(android.content.Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                showExactAlarmPermissionDialog();
            }
        }
    }

    private void showExactAlarmPermissionDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reminders Precision")
            .setMessage("To ensure reminders work correctly even when the app is closed, TaskNest needs the 'Alarms & Reminders' permission.")
            .setPositiveButton("GO TO SETTINGS", (dialog, which) -> {
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            })
            .setNegativeButton("NOT NOW", null)
            .show();
    }

    // ── View Binding ───────────────────────────────────────────
    private void bindViews() {
        textViewGreeting         = findViewById(R.id.textViewGreeting);
        textViewTodayDate        = findViewById(R.id.textViewTodayDate);
        textViewMonthYear        = findViewById(R.id.textViewMonthYear);
        textViewProgressPercent  = findViewById(R.id.textViewProgressPercent);
        textViewProgressSubtitle = findViewById(R.id.textViewProgressSubtitle);
        textViewProgressCompleted= findViewById(R.id.textViewProgressCompleted);
        textViewTasksRemaining   = findViewById(R.id.textViewTasksRemaining);
        textViewStatToday        = findViewById(R.id.textViewStatToday);
        textViewStatCompleted    = findViewById(R.id.textViewStatCompleted);
        textViewStatStreak       = findViewById(R.id.textViewStatStreak);
        progressBarDaily         = findViewById(R.id.progressBarDaily);

        focusNestCard            = findViewById(R.id.focusNestCard);
        textViewFocusTitle       = focusNestCard.findViewById(R.id.textViewFocusTitle);
        textViewFocusCategory    = focusNestCard.findViewById(R.id.textViewFocusCategory);
        textViewFocusDueTime     = focusNestCard.findViewById(R.id.textViewFocusDueTime);
        btnMarkDone              = focusNestCard.findViewById(R.id.btnMarkDone);

        layoutEmptyState         = findViewById(R.id.layoutEmptyState);
        btnEmptyAddTask          = layoutEmptyState.findViewById(R.id.btnEmptyAddTask);

        // "View all" → Tasks screen
        TextView textViewViewAll = findViewById(R.id.textViewViewAll);
        textViewViewAll.setOnClickListener(v -> navigateToTasks());
    }

    // ── Header: greeting + date ────────────────────────────────
    private void setupHeader() {
        // Dynamic greeting
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12) greeting = "Good morning 👋";
        else if (hour < 17) greeting = "Good afternoon 👋";
        else greeting = "Good evening 👋";
        textViewGreeting.setText(greeting);

        // Today's date
        SimpleDateFormat dayFmt = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault());
        textViewTodayDate.setText(dayFmt.format(new Date()));

        // Month/Year label above the strip
        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        textViewMonthYear.setText(monthFmt.format(new Date()));

        // Streak (static for now — 1 day start)
        textViewStatStreak.setText("1");

        // Empty state CTA
        btnEmptyAddTask.setOnClickListener(v -> navigateToAddTask());
    }

    // ── Weekly Date Strip ──────────────────────────────────────
    private void setupWeeklyStrip() {
        LinearLayout layoutWeeklyDates = findViewById(R.id.layoutWeeklyDates);

        Calendar cal = Calendar.getInstance();
        // Move to Monday of this week
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK); // Sun=1 … Sat=7
        int daysFromMon = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        cal.add(Calendar.DAY_OF_YEAR, -daysFromMon);

        String[] dayNames = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        Calendar today = Calendar.getInstance();

        for (int i = 0; i < 7; i++) {
            View view = getLayoutInflater().inflate(R.layout.weekly_date_item, layoutWeeklyDates, false);
            TextView tvDay    = view.findViewById(R.id.textViewDayName);
            TextView tvNum    = view.findViewById(R.id.textViewDayNumber);
            View     todayDot = view.findViewById(R.id.viewTodayDot);

            tvDay.setText(dayNames[i]);
            tvNum.setText(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));

            boolean isToday = (cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                    && cal.get(Calendar.YEAR) == today.get(Calendar.YEAR));

            if (isToday) {
                view.setSelected(true);
                todayDot.setVisibility(View.VISIBLE);
                // White text for selected day
                tvDay.setTextColor(0xCCFFFFFF);
                tvNum.setTextColor(0xFFFFFFFF);
            }

            final long selectedDate = cal.getTimeInMillis();
            view.setOnClickListener(v -> filterByDate(selectedDate));

            layoutWeeklyDates.addView(view);
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    // ── Task RecyclerView + ViewModel ─────────────────────────
    private void setupTaskList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(false);

        adapter = new TaskAdapter();
        recyclerView.setAdapter(adapter);

        // Card tap → edit
        adapter.setOnItemClickListener(task -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            intent.putExtra("TASK_ID", task.getId());
            startActivity(intent);
        });

        // Checkbox toggle → update completion
        adapter.setOnCheckToggleListener(task -> {
            task.setCompleted(!task.isCompleted());
            taskViewModel.update(task);
        });

        // FAB
        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v -> navigateToAddTask());
    }

    // ── Observe all tasks + update UI ─────────────────────────
    private void observeTasks() {
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskViewModel.getAllTasks().observe(this, this::refreshUI);
    }

    private void refreshUI(List<Task> tasks) {
        adapter.setTasks(tasks);

        int total     = tasks.size();
        int completed = 0;
        Task topPriorityTask = null;

        for (Task t : tasks) {
            if (t.isCompleted()) completed++;
            if (!t.isCompleted()) {
                if (topPriorityTask == null) {
                    topPriorityTask = t;
                } else if (priorityScore(t.getPriority()) > priorityScore(topPriorityTask.getPriority())) {
                    topPriorityTask = t;
                }
            }
        }

        int remaining = total - completed;
        int progress  = (total == 0) ? 0 : (int) ((completed / (float) total) * 100);

        // Stats strip
        textViewStatToday.setText(String.valueOf(total));
        textViewStatCompleted.setText(String.valueOf(completed));

        // Progress card
        animateProgress(progress);
        textViewProgressPercent.setText(progress + "%");
        textViewProgressSubtitle.setText(getMotivationalText(progress));
        textViewProgressCompleted.setText("✓  " + completed + " Done");
        textViewTasksRemaining.setText("⏳  " + remaining + " Remaining");

        // Focus Nest
        focusTask = topPriorityTask;
        if (topPriorityTask != null) {
            focusNestCard.setVisibility(View.VISIBLE);
            textViewFocusTitle.setText(topPriorityTask.getTitle());
            textViewFocusCategory.setText(topPriorityTask.getCategory() != null
                    ? topPriorityTask.getCategory().toUpperCase() : "TASK");
            textViewFocusDueTime.setText("⏰  Due " + (topPriorityTask.getDueTime() != null
                    ? topPriorityTask.getDueTime() : "—"));
            btnMarkDone.setOnClickListener(v -> {
                if (focusTask != null) {
                    focusTask.setCompleted(true);
                    taskViewModel.update(focusTask);
                }
            });
        } else {
            focusNestCard.setVisibility(View.GONE);
        }

        // Empty state
        if (tasks.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            focusNestCard.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    // ── Helpers ───────────────────────────────────────────────
    private void animateProgress(int targetProgress) {
        ObjectAnimator animator = ObjectAnimator.ofInt(progressBarDaily, "progress", 0, targetProgress);
        animator.setDuration(900);
        animator.start();
    }

    private String getMotivationalText(int progress) {
        if (progress == 0)       return "Let's start strong today! 💪";
        else if (progress <= 25) return "Great start — keep the momentum!";
        else if (progress <= 50) return "Halfway there, you've got this!";
        else if (progress <= 75) return "You're doing amazing today! 🔥";
        else if (progress < 100) return "Almost done — finish strong! 🏆";
        else                     return "All tasks complete! You crushed it 🎉";
    }

    private int priorityScore(String priority) {
        if (priority == null) return 0;
        switch (priority.trim()) {
            case "High":   return 3;
            case "Medium": return 2;
            case "Low":    return 1;
            default:       return 0;
        }
    }

    private void filterByDate(long dateMillis) {
        // Observe tasks for that specific date
        taskViewModel.getTasksByDate(dateMillis).observe(this, tasks -> {
            adapter.setTasks(tasks);
            boolean empty = tasks == null || tasks.isEmpty();
            layoutEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    private void navigateToAddTask() {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        startActivity(intent);
    }

    private void navigateToTasks() {
        Intent intent = new Intent(this, TasksActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    // ── Bottom Navigation ─────────────────────────────────────
    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setBackground(null);
        bottomNav.getMenu().getItem(2).setEnabled(false);
        bottomNav.getMenu().getItem(0).setChecked(true);

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_tasks) {
                navigateToTasks();
                return true;
            } else if (item.getItemId() == R.id.nav_calendar) {
                Intent intent = new Intent(this, CalendarActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_settings) {
                Intent intent = new Intent(this, SettingsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            }
            return item.getItemId() == R.id.nav_dashboard;
        });
    }
}
