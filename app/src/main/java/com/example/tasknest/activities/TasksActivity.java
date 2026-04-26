package com.example.tasknest.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasknest.R;
import com.example.tasknest.adapters.AllTaskAdapter;
import com.example.tasknest.models.Task;
import com.example.tasknest.viewmodels.TaskViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class TasksActivity extends AppCompatActivity {

    private TaskViewModel taskViewModel;
    private AllTaskAdapter pendingAdapter;
    private AllTaskAdapter completedAdapter;

    private TextView textViewTaskCount;
    private TextView textViewPendingCount;
    private TextView textViewCompletedCount;
    private LinearLayout layoutPendingEmpty;
    private LinearLayout layoutCompletedEmpty;

    private List<Task> allTasks = new ArrayList<>();
    private String activeFilter = "All"; // current chip filter

    // Filter chip labels
    private static final String[] CHIP_LABELS = {"All", "Work", "Finance", "Shopping", "Personal"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        bindViews();
        buildFilterChips();
        setupRecyclerViews();
        setupSearch();
        setupFab();
        setupBottomNavigation();
        observeTasks();
    }

    // ── View binding ───────────────────────────────────────────
    private void bindViews() {
        textViewTaskCount     = findViewById(R.id.textViewTaskCount);
        textViewPendingCount  = findViewById(R.id.textViewPendingCount);
        textViewCompletedCount= findViewById(R.id.textViewCompletedCount);
        layoutPendingEmpty    = findViewById(R.id.layoutPendingEmpty);
        layoutCompletedEmpty  = findViewById(R.id.layoutCompletedEmpty);

        // "Create New" CTA inside the idea card
        TextView btnCreateNew = findViewById(R.id.btnCreateNew);
        btnCreateNew.setOnClickListener(v -> navigateToAddTask());
    }

    // ── Filter Chips ───────────────────────────────────────────
    private void buildFilterChips() {
        LinearLayout layoutChips = findViewById(R.id.layoutChips);
        layoutChips.removeAllViews();

        for (String label : CHIP_LABELS) {
            TextView chip = (TextView) getLayoutInflater()
                    .inflate(android.R.layout.simple_list_item_1, layoutChips, false);
            chip.setText(label);
            chip.setTextSize(14f);
            chip.setTextColor(activeFilter.equals(label) ? 0xFFFFFFFF : 0xFF4A5F64);
            chip.setBackgroundResource(R.drawable.bg_filter_chip_selector);
            chip.setSelected(activeFilter.equals(label));
            chip.setPadding(dpToPx(24), dpToPx(12), dpToPx(24), dpToPx(12));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMarginEnd(dpToPx(10));
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                activeFilter = label;
                buildFilterChips(); // rebuild to update selected states
                applyFilterAndSearch(getSearchQuery());
            });

            layoutChips.addView(chip);
        }
    }

    // ── RecyclerViews ─────────────────────────────────────────
    private void setupRecyclerViews() {
        RecyclerView rvPending = findViewById(R.id.recyclerViewPending);
        rvPending.setLayoutManager(new LinearLayoutManager(this));
        rvPending.setHasFixedSize(false);
        pendingAdapter = new AllTaskAdapter();
        rvPending.setAdapter(pendingAdapter);

        RecyclerView rvCompleted = findViewById(R.id.recyclerViewCompleted);
        rvCompleted.setLayoutManager(new LinearLayoutManager(this));
        rvCompleted.setHasFixedSize(false);
        completedAdapter = new AllTaskAdapter();
        rvCompleted.setAdapter(completedAdapter);

        // Card click → edit
        pendingAdapter.setOnItemClickListener(task -> editTask(task));
        completedAdapter.setOnItemClickListener(task -> editTask(task));

        // Checkbox toggle → flip completion in DB
        pendingAdapter.setOnCheckToggleListener(task -> {
            task.setCompleted(!task.isCompleted());
            taskViewModel.update(task);
        });
        completedAdapter.setOnCheckToggleListener(task -> {
            task.setCompleted(!task.isCompleted());
            taskViewModel.update(task);
        });
    }

    // ── Search ────────────────────────────────────────────────
    private void setupSearch() {
        EditText editTextSearch = findViewById(R.id.editTextSearch);
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilterAndSearch(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private String getSearchQuery() {
        EditText et = findViewById(R.id.editTextSearch);
        return et != null ? et.getText().toString() : "";
    }

    // ── Task observation ──────────────────────────────────────
    private void observeTasks() {
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskViewModel.getAllTasks().observe(this, tasks -> {
            allTasks = tasks != null ? tasks : new ArrayList<>();
            applyFilterAndSearch(getSearchQuery());
        });
    }

    // ── Filter + search logic ─────────────────────────────────
    private void applyFilterAndSearch(String query) {
        List<Task> filtered = new ArrayList<>();
        String q = query.trim().toLowerCase();

        for (Task t : allTasks) {
            // Category filter
            boolean passesFilter = "All".equals(activeFilter)
                    || (t.getCategory() != null
                        && t.getCategory().equalsIgnoreCase(activeFilter));
            if (!passesFilter) continue;

            // Search query
            if (!q.isEmpty()) {
                boolean matchTitle = t.getTitle() != null
                        && t.getTitle().toLowerCase().contains(q);
                boolean matchCat   = t.getCategory() != null
                        && t.getCategory().toLowerCase().contains(q);
                if (!matchTitle && !matchCat) continue;
            }

            filtered.add(t);
        }

        // Split pending / completed
        List<Task> pending   = new ArrayList<>();
        List<Task> completed = new ArrayList<>();
        for (Task t : filtered) {
            if (t.isCompleted()) completed.add(t);
            else pending.add(t);
        }

        pendingAdapter.setTasks(pending);
        completedAdapter.setTasks(completed);

        // Update counts
        textViewPendingCount.setText(String.valueOf(pending.size()));
        textViewCompletedCount.setText(String.valueOf(completed.size()));

        // Dynamic subtitle
        int total = filtered.size();
        if (total == 0) {
            textViewTaskCount.setText("No tasks found");
        } else if ("All".equals(activeFilter)) {
            textViewTaskCount.setText("You have " + pending.size() + " task"
                    + (pending.size() == 1 ? "" : "s") + " pending.");
        } else {
            textViewTaskCount.setText(total + " task" + (total == 1 ? "" : "s")
                    + " in " + activeFilter);
        }

        // Empty state visibility
        layoutPendingEmpty.setVisibility(pending.isEmpty() ? View.VISIBLE : View.GONE);
        layoutCompletedEmpty.setVisibility(completed.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ── Navigation helpers ─────────────────────────────────────
    private void editTask(Task task) {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        intent.putExtra("TASK_ID", task.getId());
        startActivity(intent);
    }

    private void navigateToAddTask() {
        startActivity(new Intent(this, AddEditTaskActivity.class));
    }

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fabAddTask);
        fab.setOnClickListener(v -> navigateToAddTask());
    }

    // ── Bottom Navigation ─────────────────────────────────────
    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setBackground(null);
        bottomNav.getMenu().getItem(2).setEnabled(false);
        bottomNav.getMenu().getItem(1).setChecked(true);

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_dashboard) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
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
            return item.getItemId() == R.id.nav_tasks;
        });
    }

    // ── Util ──────────────────────────────────────────────────
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
