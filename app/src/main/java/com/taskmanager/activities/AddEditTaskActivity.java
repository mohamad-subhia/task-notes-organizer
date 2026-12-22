package com.taskmanager.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputLayout;
import com.taskmanager.models.Reminder;
import com.taskmanager.models.Task;
import com.taskmanager.services.ReminderService;
import com.taskmanager.services.SoundService;
import com.taskmanager.services.TaskService;
import com.taskmanager.utils.Constants;
import com.taskmanager.utils.DateFormatter;

import java.util.Calendar;

public class AddEditTaskActivity extends BaseActivity {

    private Toolbar toolbar;
    private android.widget.LinearLayout rootLayout;
    private EditText etTitle, etDescription;
    private RadioGroup rgPriority;
    private RadioButton rbNormal, rbImportant, rbUrgent;
    private TextView tvDueDate, tvReminderDate;
    private Button btnSelectDate, btnSelectReminder, btnSave;
    private TextInputLayout tilTitle, tilDescription;

    private TaskService taskService;
    private ReminderService reminderService;
    private SoundService soundService;

    private boolean isEditMode = false;
    private Task currentTask;
    private String selectedDueDate = "";
    private String selectedReminderDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getResId("activity_add_edit_task", "layout"));

        initServices();
        initViews();
        setupToolbar();
        applyTheme();
        loadTaskData();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
    }

    private void initServices() {
        taskService = TaskService.getInstance(this);
        reminderService = ReminderService.getInstance(this);
        soundService = SoundService.getInstance(this);
    }

    private void initViews() {
        toolbar = findViewById(getResId("toolbar", "id"));
        rootLayout = findViewById(getResId("root_layout", "id"));
        etTitle = findViewById(getResId("et_title", "id"));
        etDescription = findViewById(getResId("et_description", "id"));
        rgPriority = findViewById(getResId("rg_priority", "id"));
        rbNormal = findViewById(getResId("rb_normal", "id"));
        rbImportant = findViewById(getResId("rb_important", "id"));
        rbUrgent = findViewById(getResId("rb_urgent", "id"));
        tvDueDate = findViewById(getResId("tv_due_date", "id"));
        tvReminderDate = findViewById(getResId("tv_reminder_date", "id"));
        btnSelectDate = findViewById(getResId("btn_select_date", "id"));
        btnSelectReminder = findViewById(getResId("btn_select_reminder", "id"));
        btnSave = findViewById(getResId("btn_save", "id"));

        // Try to get TextInputLayouts if they exist in your layout
        try {
            tilTitle = (TextInputLayout) etTitle.getParent().getParent();
            tilDescription = (TextInputLayout) etDescription.getParent().getParent();
        } catch (Exception e) {
            // If TextInputLayouts don't exist, that's okay
            tilTitle = null;
            tilDescription = null;
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? getString(com.taskmanager.R.string.edit_task) : getString(com.taskmanager.R.string.add_task));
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

        // Apply theme to save button
        if (btnSave != null) {
            com.taskmanager.utils.UiUtils.rounded(btnSave, primaryColor, 14);
            btnSave.setTextColor(0xFFFFFFFF); // White text
        }

        // Apply theme to date selection buttons
        if (btnSelectDate != null) {
            btnSelectDate.setTextColor(primaryColor);
        }
        if (btnSelectReminder != null) {
            btnSelectReminder.setTextColor(primaryColor);
        }

        // Apply theme to TextInputLayouts
        if (tilTitle != null) {
            tilTitle.setBoxStrokeColor(primaryColor);
            tilTitle.setHintTextColor(ColorStateList.valueOf(secondaryColor));
        }
        if (tilDescription != null) {
            tilDescription.setBoxStrokeColor(primaryColor);
            tilDescription.setHintTextColor(ColorStateList.valueOf(secondaryColor));
        }

        // Apply theme to radio buttons
        applyRadioButtonTheme(rbNormal, primaryColor);
        applyRadioButtonTheme(rbImportant, primaryColor);
        applyRadioButtonTheme(rbUrgent, primaryColor);

        // Apply theme to date display TextViews
        if (tvDueDate != null) {
            tvDueDate.setBackgroundResource(com.taskmanager.R.drawable.bg_value_chip);
            tvDueDate.setTextColor(Constants.TEXT_PRIMARY);
        }
        if (tvReminderDate != null) {
            tvReminderDate.setBackgroundResource(com.taskmanager.R.drawable.bg_value_chip);
            tvReminderDate.setTextColor(Constants.TEXT_PRIMARY);
        }
    }

    private void applyRadioButtonTheme(RadioButton radioButton, int color) {
        if (radioButton != null) {
            ColorStateList colorStateList = new ColorStateList(
                    new int[][]{
                            new int[]{-android.R.attr.state_checked},
                            new int[]{android.R.attr.state_checked}
                    },
                    new int[]{
                            adjustColorAlpha(color, 0.5f),
                            color
                    }
            );
            radioButton.setButtonTintList(colorStateList);
            radioButton.setTextColor(Constants.TEXT_PRIMARY);
        }
    }

    private int adjustColorAlpha(int color, float factor) {
        int alpha = Math.round(android.graphics.Color.alpha(color) * factor);
        int red = android.graphics.Color.red(color);
        int green = android.graphics.Color.green(color);
        int blue = android.graphics.Color.blue(color);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }

    private void loadTaskData() {
        if (getIntent().hasExtra(Constants.KEY_TASK)) {
            isEditMode = true;
            currentTask = (Task) getIntent().getSerializableExtra(Constants.KEY_TASK);

            if (currentTask != null) {
                etTitle.setText(currentTask.getTitle());
                etDescription.setText(currentTask.getDescription());

                // Set priority
                int priorityId = 0;
                switch (currentTask.getPriority()) {
                    case Task.PRIORITY_NORMAL:
                        priorityId = getResId("rb_normal", "id");
                        break;
                    case Task.PRIORITY_IMPORTANT:
                        priorityId = getResId("rb_important", "id");
                        break;
                    case Task.PRIORITY_URGENT:
                        priorityId = getResId("rb_urgent", "id");
                        break;
                }
                rgPriority.check(priorityId);

                // Set due date
                if (currentTask.getDueDate() != null && !currentTask.getDueDate().isEmpty()) {
                    selectedDueDate = currentTask.getDueDate();
                    tvDueDate.setText(DateFormatter.formatDateTime(selectedDueDate));
                    tvDueDate.setVisibility(View.VISIBLE);
                }

                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(getString(com.taskmanager.R.string.edit_task));
                }
            }
        } else {
            currentTask = new Task();
        }
    }

    private void setupListeners() {
        btnSelectDate.setOnClickListener(v -> {
            soundService.playButtonSound();
            showDatePicker();
        });

        btnSelectReminder.setOnClickListener(v -> {
            soundService.playButtonSound();
            if (selectedDueDate.isEmpty()) {
                Toast.makeText(this, getString(com.taskmanager.R.string.select_date_first), Toast.LENGTH_SHORT).show();
            } else {
                showReminderPicker();
            }
        });

        btnSave.setOnClickListener(v -> {
            soundService.playButtonSound();
            saveTask();
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (!selectedDueDate.isEmpty()) {
            int[] components = DateFormatter.parseDateComponents(selectedDueDate);
            calendar.set(components[0], components[1], components[2], components[3], components[4]);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    showTimePicker(year, month, dayOfMonth);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedDueDate = DateFormatter.getDateFromCalendar(year, month, day, hourOfDay, minute);
                    tvDueDate.setText(DateFormatter.formatDateTime(selectedDueDate));
                    tvDueDate.setVisibility(View.VISIBLE);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );
        timePickerDialog.show();
    }

    private void showReminderPicker() {
        int[] dueComponents = DateFormatter.parseDateComponents(selectedDueDate);
        Calendar calendar = Calendar.getInstance();
        calendar.set(dueComponents[0], dueComponents[1], dueComponents[2], dueComponents[3], dueComponents[4]);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    showReminderTimePicker(year, month, dayOfMonth);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }

    private void showReminderTimePicker(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedReminderDate = DateFormatter.getDateFromCalendar(year, month, day, hourOfDay, minute);
                    tvReminderDate.setText(DateFormatter.formatDateTime(selectedReminderDate));
                    tvReminderDate.setVisibility(View.VISIBLE);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );
        timePickerDialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, getString(com.taskmanager.R.string.error_empty_title), Toast.LENGTH_SHORT).show();
            etTitle.requestFocus();
            return;
        }

        // Get selected priority
        int priority = Task.PRIORITY_NORMAL;
        int selectedId = rgPriority.getCheckedRadioButtonId();
        if (selectedId == getResId("rb_important", "id")) {
            priority = Task.PRIORITY_IMPORTANT;
        } else if (selectedId == getResId("rb_urgent", "id")) {
            priority = Task.PRIORITY_URGENT;
        }

        currentTask.setTitle(title);
        currentTask.setDescription(description);
        currentTask.setPriority(priority);
        currentTask.setDueDate(selectedDueDate);

        long result;
        if (isEditMode) {
            result = taskService.updateTask(currentTask);
            Toast.makeText(this, getString(com.taskmanager.R.string.task_updated), Toast.LENGTH_SHORT).show();
        } else {
            result = taskService.addTask(currentTask);
            currentTask.setId((int) result);
            Toast.makeText(this, getString(com.taskmanager.R.string.task_added), Toast.LENGTH_SHORT).show();
        }

        // Add reminder if selected
        if (!selectedReminderDate.isEmpty() && result > 0) {
            Reminder reminder = new Reminder(currentTask.getId(), selectedReminderDate);
            reminderService.addReminder(reminder);
        }

        finish();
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