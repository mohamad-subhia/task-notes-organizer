package com.taskmanager.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.taskmanager.adapters.TaskAdapter;
import com.taskmanager.models.Task;
import com.taskmanager.services.TaskService;

import java.util.ArrayList;
import java.util.List;

public class ReportsActivity extends BaseActivity {

    private Toolbar toolbar;
    private LinearLayout rootLayout;
    private RecyclerView rvUrgentTasks, rvCompletedTasks;
    private TextView tvUrgentCount, tvCompletedCount, tvTotalCount, tvPendingCount;
    private TextView tvUrgentEmpty, tvCompletedEmpty;
    private CardView cardStats, cardUrgent, cardCompleted;

    private TaskService taskService;
    private TaskAdapter urgentAdapter, completedAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResId("activity_reports", "layout"));

        initServices();
        initViews();
        setupToolbar();
        applyTheme();
        setupRecyclerViews();
        loadReports();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
        loadReports();
    }

    private void initServices() {
        taskService = TaskService.getInstance(this);
    }

    private void initViews() {
        toolbar = findViewById(getResId("toolbar", "id"));
        rootLayout = findViewById(getResId("root_layout", "id"));
        rvUrgentTasks = findViewById(getResId("rv_urgent_tasks", "id"));
        rvCompletedTasks = findViewById(getResId("rv_completed_tasks", "id"));

        tvUrgentCount = findViewById(getResId("tv_urgent_count", "id"));
        tvCompletedCount = findViewById(getResId("tv_completed_count", "id"));
        tvTotalCount = findViewById(getResId("tv_total_count", "id"));
        tvPendingCount = findViewById(getResId("tv_pending_count", "id"));

        tvUrgentEmpty = findViewById(getResId("tv_urgent_empty", "id"));
        tvCompletedEmpty = findViewById(getResId("tv_completed_empty", "id"));

        // Try to find card views if they exist in your layout
        try {
            cardStats = findViewById(getResId("card_stats", "id"));
            cardUrgent = findViewById(getResId("card_urgent", "id"));
            cardCompleted = findViewById(getResId("card_completed", "id"));
        } catch (Exception e) {
            // Card views might not exist in all layouts
            cardStats = null;
            cardUrgent = null;
            cardCompleted = null;
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(com.taskmanager.R.string.reports));
        }
    }

    @Override
    protected void applyTheme() {
        int backgroundColor = getBackgroundColor();
        int primaryColor = getPrimaryColor();
        int secondaryColor = getSecondaryColor();

        // Apply background color to root layout
        if (rootLayout != null) {
            rootLayout.setBackgroundColor(backgroundColor);
        }

        // Apply toolbar color
        if (toolbar != null) {
            toolbar.setBackgroundColor(getBackgroundColor());
            toolbar.setTitleTextColor(0xFF111827);
        }

        // Apply theme to card views if they exist
        if (cardStats != null) {
            cardStats.setCardBackgroundColor(0xFFFFFFFF); // White background for cards
        }
        if (cardUrgent != null) {
            cardUrgent.setCardBackgroundColor(0xFFFFFFFF);
        }
        if (cardCompleted != null) {
            cardCompleted.setCardBackgroundColor(0xFFFFFFFF);
        }

        // Apply theme colors to statistics text
        applyStatTextColors(primaryColor, secondaryColor);

        // Update adapters with new theme colors
        if (urgentAdapter != null) {
            urgentAdapter.updateThemeColors(primaryColor, secondaryColor, backgroundColor);
        }
        if (completedAdapter != null) {
            completedAdapter.updateThemeColors(primaryColor, secondaryColor, backgroundColor);
        }
    }

    private void applyStatTextColors(int primaryColor, int secondaryColor) {
        // You can apply accent colors to the count numbers to make them stand out
        if (tvUrgentCount != null) {
            tvUrgentCount.setTextColor(primaryColor);
        }
        if (tvCompletedCount != null) {
            tvCompletedCount.setTextColor(primaryColor);
        }
        if (tvTotalCount != null) {
            tvTotalCount.setTextColor(primaryColor);
        }
        if (tvPendingCount != null) {
            tvPendingCount.setTextColor(primaryColor);
        }
    }

    private void setupRecyclerViews() {
        int primaryColor = getPrimaryColor();
        int secondaryColor = getSecondaryColor();
        int backgroundColor = getBackgroundColor();

        rvUrgentTasks.setLayoutManager(new LinearLayoutManager(this));
        rvCompletedTasks.setLayoutManager(new LinearLayoutManager(this));

        urgentAdapter = new TaskAdapter(this, new ArrayList<>(), new TaskAdapter.OnTaskListener() {
            @Override
            public void onTaskClick(Task task) {}

            @Override
            public void onTaskLongClick(Task task) {}

            @Override
            public void onTaskChecked(Task task, boolean isChecked) {}
        }, primaryColor, secondaryColor, backgroundColor);

        completedAdapter = new TaskAdapter(this, new ArrayList<>(), new TaskAdapter.OnTaskListener() {
            @Override
            public void onTaskClick(Task task) {}

            @Override
            public void onTaskLongClick(Task task) {}

            @Override
            public void onTaskChecked(Task task, boolean isChecked) {}
        }, primaryColor, secondaryColor, backgroundColor);

        rvUrgentTasks.setAdapter(urgentAdapter);
        rvCompletedTasks.setAdapter(completedAdapter);
    }

    private void loadReports() {
        // Load statistics
        int totalCount = taskService.getTotalTasksCount();
        int completedCount = taskService.getCompletedTasksCount();
        int pendingCount = totalCount - completedCount;
        int urgentCount = taskService.getUrgentTasksCount();

        tvTotalCount.setText(String.valueOf(totalCount));
        tvCompletedCount.setText(String.valueOf(completedCount));
        tvPendingCount.setText(String.valueOf(pendingCount));
        tvUrgentCount.setText(String.valueOf(urgentCount));

        // Load urgent tasks
        List<Task> urgentTasks = taskService.getTasksByPriority(Task.PRIORITY_URGENT);
        urgentTasks.removeIf(Task::isDone);

        if (urgentTasks.isEmpty()) {
            rvUrgentTasks.setVisibility(View.GONE);
            tvUrgentEmpty.setVisibility(View.VISIBLE);
        } else {
            rvUrgentTasks.setVisibility(View.VISIBLE);
            tvUrgentEmpty.setVisibility(View.GONE);
            urgentAdapter.updateTasks(urgentTasks);
        }

        // Load completed tasks
        List<Task> completedTasks = taskService.getCompletedTasks();

        if (completedTasks.isEmpty()) {
            rvCompletedTasks.setVisibility(View.GONE);
            tvCompletedEmpty.setVisibility(View.VISIBLE);
        } else {
            rvCompletedTasks.setVisibility(View.VISIBLE);
            tvCompletedEmpty.setVisibility(View.GONE);
            completedAdapter.updateTasks(completedTasks);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private int getResId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}