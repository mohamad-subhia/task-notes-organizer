package com.taskmanager.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.taskmanager.adapters.TaskAdapter;
import com.taskmanager.models.Task;
import com.taskmanager.services.SoundService;
import com.taskmanager.services.TaskService;
import com.taskmanager.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class TasksActivity extends BaseActivity implements TaskAdapter.OnTaskListener {

    private Toolbar toolbar;
    private LinearLayout rootLayout;
    private RecyclerView recyclerView;
    private TaskAdapter taskAdapter;
    private FloatingActionButton fabAdd;
    private EditText etSearch;
    private TextView tvEmpty;
    private ImageView ivEmpty;

    private TaskService taskService;
    private SoundService soundService;

    private List<Task> allTasks;
    private int currentFilter = 0; // 0=all, 1=normal, 2=important, 3=urgent

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResId("activity_tasks", "layout"));

        initServices();
        initViews();
        setupToolbar();
        applyTheme();
        setupRecyclerView();
        setupSearch();
        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
        loadTasks();
    }

    private void initServices() {
        taskService = TaskService.getInstance(this);
        soundService = SoundService.getInstance(this);
    }

    private void initViews() {
        toolbar = findViewById(getResId("toolbar", "id"));
        rootLayout = findViewById(getResId("root_layout", "id"));
        recyclerView = findViewById(getResId("recycler_view", "id"));
        fabAdd = findViewById(getResId("fab_add", "id"));
        etSearch = findViewById(getResId("et_search", "id"));
        tvEmpty = findViewById(getResId("tv_empty", "id"));
        ivEmpty = findViewById(getResId("iv_empty", "id"));

        fabAdd.setOnClickListener(v -> {
            soundService.playButtonSound();
            Intent intent = new Intent(TasksActivity.this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(com.taskmanager.R.string.tasks));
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

        // Apply FAB color
        if (fabAdd != null) {
            fabAdd.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            fabAdd.setRippleColor(ColorStateList.valueOf(secondaryColor));
        }

        // Apply search bar styling
        if (etSearch != null) {
            etSearch.setHintTextColor(adjustColorAlpha(Constants.TEXT_SECONDARY, 0.7f));
        }

        // Update adapter with new theme colors
        if (taskAdapter != null) {
            taskAdapter.updateThemeColors(primaryColor, secondaryColor, backgroundColor);
        }
    }

    private int adjustColorAlpha(int color, float factor) {
        int alpha = Math.round(android.graphics.Color.alpha(color) * factor);
        int red = android.graphics.Color.red(color);
        int green = android.graphics.Color.green(color);
        int blue = android.graphics.Color.blue(color);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        allTasks = new ArrayList<>();
        taskAdapter = new TaskAdapter(this, allTasks, this, getPrimaryColor(), getSecondaryColor(), getBackgroundColor());
        recyclerView.setAdapter(taskAdapter);
        com.taskmanager.utils.UiUtils.pressable(fabAdd);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchTasks(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadTasks() {
        if (currentFilter == 0) {
            allTasks = taskService.getAllTasks();
        } else {
            allTasks = taskService.getTasksByPriority(currentFilter - 1);
        }
        updateUI();
    }

    private void searchTasks(String query) {
        if (query.isEmpty()) {
            loadTasks();
        } else {
            allTasks = taskService.searchTasks(query);
            updateUI();
        }
    }

    private void updateUI() {
        taskAdapter.updateTasks(allTasks);

        if (allTasks.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
            ivEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(etSearch.getText().toString().isEmpty() ?
                    getString(com.taskmanager.R.string.no_tasks) : getString(com.taskmanager.R.string.no_search_results));
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
            ivEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(getResId("menu_tasks", "menu"), menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == getResId("action_filter", "id")) {
            showFilterDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showFilterDialog() {
        soundService.playButtonSound();
        String[] filters = {getString(com.taskmanager.R.string.all), getString(com.taskmanager.R.string.priority_normal), getString(com.taskmanager.R.string.priority_important), getString(com.taskmanager.R.string.priority_urgent)};

        new AlertDialog.Builder(this)
                .setTitle(getString(com.taskmanager.R.string.filter_tasks))
                .setSingleChoiceItems(filters, currentFilter, (dialog, which) -> {
                    currentFilter = which;
                    loadTasks();
                    dialog.dismiss();
                })
                .setNegativeButton(getString(com.taskmanager.R.string.cancel), null)
                .show();
    }

    @Override
    public void onTaskClick(Task task) {
        soundService.playButtonSound();
        Intent intent = new Intent(TasksActivity.this, AddEditTaskActivity.class);
        intent.putExtra(Constants.KEY_TASK, task);
        intent.putExtra(Constants.KEY_IS_EDIT, true);
        startActivity(intent);
    }

    @Override
    public void onTaskLongClick(Task task) {
        soundService.playButtonSound();
        showDeleteDialog(task);
    }

    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        soundService.playButtonSound();
        task.setDone(isChecked);
        taskService.updateTask(task);
        String message = isChecked ? getString(com.taskmanager.R.string.task_completed) : getString(com.taskmanager.R.string.task_restored);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        loadTasks();
    }

    private void showDeleteDialog(Task task) {
        new AlertDialog.Builder(this)
                .setTitle(getString(com.taskmanager.R.string.delete_task_title))
                .setMessage(getString(com.taskmanager.R.string.delete_task_message))
                .setPositiveButton(getString(com.taskmanager.R.string.delete), (dialog, which) -> {
                    soundService.playButtonSound();
                    taskService.deleteTask(task.getId());
                    Toast.makeText(this, getString(com.taskmanager.R.string.task_deleted), Toast.LENGTH_SHORT).show();
                    loadTasks();
                })
                .setNegativeButton(getString(com.taskmanager.R.string.cancel), null)
                .show();
    }

    private int getResId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}