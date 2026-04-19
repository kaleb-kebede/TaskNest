package com.example.tasknest.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.adapters.CalendarDateAdapter;
import com.example.tasknest.adapters.CalendarTaskAdapter;
import com.example.tasknest.models.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarActivity extends AppCompatActivity {
    private CalendarDateAdapter dateAdapter;
    private CalendarTaskAdapter taskAdapter;
    private Calendar selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        setupBottomNavigation();
        setupCalendarList();
        setupDailyTaskList();
        
        // Initial state: September 15, 2024
        selectedDate = Calendar.getInstance();
        selectedDate.set(2024, Calendar.SEPTEMBER, 15);
        updateSelectedDateUI();
    }

    private void setupCalendarList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewCalendarGrid);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        
        dateAdapter = new CalendarDateAdapter(date -> {
            selectedDate = date;
            updateSelectedDateUI();
        });
        recyclerView.setAdapter(dateAdapter);

        // Populate September 2024 (as seen in mockup)
        List<Calendar> dates = new ArrayList<>();
        
        // Add days from last month (Aug 25-31)
        for (int i = 25; i <= 31; i++) {
            Calendar cal = Calendar.getInstance();
            cal.set(2024, Calendar.AUGUST, i);
            dates.add(cal);
        }
        
        // Add days of September (1-30)
        List<Calendar> taskDates = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            Calendar cal = Calendar.getInstance();
            cal.set(2024, Calendar.SEPTEMBER, i);
            dates.add(cal);
            
            // Mock indicators on specific days from mockup: 1, 3, 6, 10, 15, 18
            if (i == 1 || i == 3 || i == 6 || i == 10 || i == 15 || i == 18) {
                taskDates.add(cal);
            }
        }
        
        // Add days from next month (Oct 1-5)
        for (int i = 1; i <= 5; i++) {
            Calendar cal = Calendar.getInstance();
            cal.set(2024, Calendar.OCTOBER, i);
            dates.add(cal);
        }

        Calendar initialSelected = Calendar.getInstance();
        initialSelected.set(2024, Calendar.SEPTEMBER, 15);
        dateAdapter.setDates(dates, initialSelected, taskDates);
    }

    private void setupDailyTaskList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewDailyTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        taskAdapter = new CalendarTaskAdapter();
        recyclerView.setAdapter(taskAdapter);

        // Mock tasks for Sep 15th matching mockup
        List<Task> mockTasks = new ArrayList<>();
        mockTasks.add(new Task("Architectural Review - Phase 1", "", 0, "09:00 AM", "High", "WORK", false));
        mockTasks.add(new Task("Weekly Invoice Processing", "", 0, "02:30 PM", "Med", "INVOICES", false));
        mockTasks.add(new Task("Organic Grocery Run", "", 0, "06:00 PM", "Low", "SHOPPING", false));
        
        taskAdapter.setTasks(mockTasks);
    }

    private void updateSelectedDateUI() {
        TextView textViewDate = findViewById(R.id.textViewSelectedDate);
        String day = String.valueOf(selectedDate.get(Calendar.DAY_OF_MONTH));
        String suffix = getDayOfMonthSuffix(selectedDate.get(Calendar.DAY_OF_MONTH));
        textViewDate.setText("Tasks for September\n" + day + suffix);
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
