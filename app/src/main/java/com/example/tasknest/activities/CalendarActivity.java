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

public class CalendarActivity extends AppCompatActivity {
    private CalendarDateAdapter dateAdapter;
    private CalendarTaskAdapter taskAdapter;
    private Calendar selectedDate;
    private TaskViewModel taskViewModel;
    private LiveData<List<Task>> currentDailyObserver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        selectedDate = Calendar.getInstance(); // Default to today
        
        setupBottomNavigation();
        setupCalendarList();
        setupDailyTaskList();
        
        updateSelectedDateUI();
    }

    private void setupCalendarList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewCalendarGrid);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        
        dateAdapter = new CalendarDateAdapter(date -> {
            selectedDate = date;
            updateSelectedDateUI();
            observeTasksForSelectedDate();
        });
        recyclerView.setAdapter(dateAdapter);

        // Populate current month (dynamic populate)
        List<Calendar> dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int month = cal.get(Calendar.MONTH);
        
        // Backfill previous month days to fill first row
        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0 for Sunday, 1 for Monday
        if (firstDayOfWeek == 0) firstDayOfWeek = 7; // Adjust if Sunday is 1
        cal.add(Calendar.DAY_OF_MONTH, - (firstDayOfWeek - 1));
        
        for (int i = 0; i < 42; i++) { // 6 weeks
            Calendar copy = (Calendar) cal.clone();
            dates.add(copy);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        // We can observe all tasks and filter dots, but for now we'll just show the grid
        taskViewModel.getAllTasks().observe(this, tasks -> {
            List<Calendar> taskDates = new ArrayList<>();
            for (Task t : tasks) {
                Calendar tCal = Calendar.getInstance();
                tCal.setTimeInMillis(t.getDueDate());
                taskDates.add(tCal);
            }
            dateAdapter.setDates(dates, selectedDate, taskDates);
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
        });
    }

    private void updateSelectedDateUI() {
        TextView textViewDate = findViewById(R.id.textViewSelectedDate);
        int day = selectedDate.get(Calendar.DAY_OF_MONTH);
        String monthName = selectedDate.getDisplayName(Calendar.MONTH, Calendar.LONG, java.util.Locale.getDefault());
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
    }
}
