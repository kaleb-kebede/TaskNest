package com.example.tasknest.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.adapters.CalendarDateAdapter;
import com.example.tasknest.adapters.CalendarTaskAdapter;
import com.example.tasknest.models.Task;
import com.example.tasknest.viewmodels.TaskViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {
    private CalendarDateAdapter dateAdapter;
    private CalendarTaskAdapter taskAdapter;
    private Calendar selectedDate; // The specific day selected
    private Calendar viewDate;     // The month currently being viewed
    private TaskViewModel taskViewModel;
    private LiveData<List<Task>> currentDailyObserver;
    private TextView textViewMonthYear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        selectedDate = Calendar.getInstance(); 
        viewDate = (Calendar) selectedDate.clone();
        
        textViewMonthYear = findViewById(R.id.textViewMonthYear);
        
        setupBottomNavigation();
        setupCalendarList();
        setupDailyTaskList();
        setupMonthNavigation();
        
        updateMonthHeader();
        updateSelectedDateUI();
    }

    private void setupMonthNavigation() {
        findViewById(R.id.buttonPrevMonth).setOnClickListener(v -> {
            viewDate.add(Calendar.MONTH, -1);
            refreshCalendarGrid();
        });
        findViewById(R.id.buttonNextMonth).setOnClickListener(v -> {
            viewDate.add(Calendar.MONTH, 1);
            refreshCalendarGrid();
        });
    }

    private void setupCalendarList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewCalendarGrid);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        
        dateAdapter = new CalendarDateAdapter(date -> {
            if (isSameDay(date, selectedDate)) {
                // If clicking an already selected day, add a task for that day
                Intent intent = new Intent(CalendarActivity.this, AddEditTaskActivity.class);
                intent.putExtra("INITIAL_DATE", date.getTimeInMillis());
                startActivity(intent);
            } else {
                selectedDate = date;
                updateSelectedDateUI();
                observeTasksForSelectedDate();
            }
        });
        recyclerView.setAdapter(dateAdapter);
        refreshCalendarGrid();
    }

    private void refreshCalendarGrid() {
        updateMonthHeader();
        
        List<Calendar> dates = new ArrayList<>();
        Calendar cal = (Calendar) viewDate.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        
        // Backfill previous month days to fill first row
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK); // 1=Sun, 2=Mon...
        // We want MON=1, TUE=2... SUN=7 for our grid starting with SUN
        cal.add(Calendar.DAY_OF_MONTH, - (firstDayOfWeek - 1));
        
        for (int i = 0; i < 42; i++) {
            Calendar copy = (Calendar) cal.clone();
            dates.add(copy);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        taskViewModel.getAllTasks().observe(this, tasks -> {
            List<Calendar> taskDates = new ArrayList<>();
            for (Task t : tasks) {
                Calendar tCal = Calendar.getInstance();
                tCal.setTimeInMillis(t.getDueDate());
                taskDates.add(tCal);
            }
            dateAdapter.setDates(dates, selectedDate, viewDate, taskDates);
        });
    }

    private void setupDailyTaskList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewDailyTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        taskAdapter = new CalendarTaskAdapter();
        recyclerView.setAdapter(taskAdapter);

        taskAdapter.setOnItemClickListener(task -> {
            Intent intent = new Intent(CalendarActivity.this, AddEditTaskActivity.class);
            intent.putExtra("TASK_ID", task.getId());
            startActivity(intent);
        });

        observeTasksForSelectedDate();
    }

    private void observeTasksForSelectedDate() {
        if (currentDailyObserver != null) {
            currentDailyObserver.removeObservers(this);
        }
        currentDailyObserver = taskViewModel.getTasksByDate(selectedDate.getTimeInMillis());
        currentDailyObserver.observe(this, tasks -> {
            taskAdapter.setTasks(tasks);
            updateTaskCountBadge(tasks.size());
        });
    }

    private void updateTaskCountBadge(int count) {
        TextView badge = findViewById(R.id.textViewTaskCountBadge);
        badge.setText(count + (count == 1 ? " Scheduled" : " Scheduled")); // Keep simple for now
    }

    private void updateMonthHeader() {
        String month = viewDate.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault());
        int year = viewDate.get(Calendar.YEAR);
        textViewMonthYear.setText(month + "\n" + year);
    }

    private void updateSelectedDateUI() {
        TextView textViewDate = findViewById(R.id.textViewSelectedDate);
        int day = selectedDate.get(Calendar.DAY_OF_MONTH);
        String monthName = selectedDate.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault());
        String suffix = getDayOfMonthSuffix(day);
        textViewDate.setText("Tasks for " + monthName + "\n" + day + suffix);
    }

    private String getDayOfMonthSuffix(final int n) {
        if (n >= 11 && n <= 13) return "th";
        switch (n % 10) {
            case 1:  return "st";
            case 2:  return "nd";
            case 3:  return "rd";
            default: return "th";
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setBackground(null);
        bottomNav.getMenu().getItem(2).setEnabled(false); // Placeholder for FAB
        bottomNav.getMenu().getItem(3).setChecked(true); // Select CALENDAR

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_dashboard) {
                Intent intent = new Intent(CalendarActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_tasks) {
                Intent intent = new Intent(CalendarActivity.this, TasksActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_settings) {
                Intent intent = new Intent(CalendarActivity.this, SettingsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            }
            return item.getItemId() == R.id.nav_calendar;
        });

        findViewById(R.id.fabAddTask).setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, AddEditTaskActivity.class);
            intent.putExtra("INITIAL_DATE", selectedDate.getTimeInMillis());
            startActivity(intent);
        });
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        if (cal1 == null || cal2 == null) return false;
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
}
