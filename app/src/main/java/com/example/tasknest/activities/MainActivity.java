package com.example.tasknest.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.adapters.TaskAdapter;
import com.example.tasknest.models.Task;
import com.example.tasknest.viewmodels.TaskViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.ProgressBar;

public class MainActivity extends AppCompatActivity {
    private TaskViewModel taskViewModel;
    private boolean isDummyDataAdded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupWeeklyOverview();
        setupBottomNavigation();

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        final TaskAdapter adapter = new TaskAdapter();
        recyclerView.setAdapter(adapter);

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskViewModel.getAllTasks().observe(this, tasks -> {
            if (tasks != null && tasks.isEmpty() && !isDummyDataAdded) {
                isDummyDataAdded = true;
                addDummyData();
            }
            adapter.setTasks(tasks);
        });

        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    private void setupWeeklyOverview() {
        LinearLayout layoutWeeklyDates = findViewById(R.id.layoutWeeklyDates);
        String[] days = { "MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN" };
        int[] numbers = { 25, 26, 27, 28, 29, 30, 31 };

        for (int i = 0; i < days.length; i++) {
            android.view.View view = getLayoutInflater().inflate(R.layout.weekly_date_item, layoutWeeklyDates, false);
            ((android.widget.TextView) view.findViewById(R.id.textViewDayName)).setText(days[i]);
            ((android.widget.TextView) view.findViewById(R.id.textViewDayNumber)).setText(String.valueOf(numbers[i]));
            if (i == 2)
                view.setSelected(true); // Default selection for WED 27
            layoutWeeklyDates.addView(view);
        }
    }

    private void setupBottomNavigation() {
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(
                R.id.bottomNavigationView);
        bottomNav.setBackground(null);
        bottomNav.getMenu().getItem(2).setEnabled(false); // Placeholder for FAB
        bottomNav.getMenu().getItem(0).setChecked(true); // Select Dashboard

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_tasks) {
                Intent intent = new Intent(MainActivity.this, TasksActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_calendar) {
                Intent intent = new Intent(MainActivity.this, CalendarActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_settings) {
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            }
            return item.getItemId() == R.id.nav_dashboard;
        });
    }

    private void addDummyData() {
        taskViewModel
                .insert(new Task("Project Kickoff Meeting", "Internal sync", 0, "10:45 AM", "High", "INTERNAL", true));
        taskViewModel.insert(new Task("Review Q3 Financial Invoices", "Tax documents review", 0, "11:00 AM", "High",
                "INVOICES", false));
        taskViewModel.insert(new Task("Design System Update", "Update client A UI", 0, "01:30 PM", "Medium",
                "FREELANCE WORK", false));
    }
}
