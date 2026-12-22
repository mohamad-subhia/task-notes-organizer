package com.taskmanager.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.taskmanager.models.AppSettings;
import com.taskmanager.services.SettingsService;
import com.taskmanager.services.SoundService;
import com.taskmanager.services.TaskService;
import com.taskmanager.services.NoteService;
import com.taskmanager.utils.Constants;

public class MainActivity extends BaseActivity {

    private LinearLayout rootLayout;
    private TextView tvAppName, tvAppSubtitle;
    private CardView cardPending, cardCompleted, cardUrgent, cardToday;
    private CardView cardTasks, cardNotes, cardReports;
    private ImageView btnSettings;

    private TaskService taskService;
    private NoteService noteService;
    private SettingsService settingsService;
    private SoundService soundService;

    private TextView tvPendingCount, tvCompletedCount, tvUrgentCount, tvTodayCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutId());

        initServices();
        com.taskmanager.utils.DemoData.seedIfEmpty(this);
        initViews();
        applyTheme(); // Call from  BaseActivity after initViews
        setupClickListeners();
        loadStatistics();

        android.view.ViewGroup content = (android.view.ViewGroup) ((android.view.ViewGroup) rootLayout.getChildAt(0)).getChildAt(0);
        com.taskmanager.utils.UiUtils.staggerIn(content);
        for (View card : new View[]{cardTasks, cardNotes, cardReports, findViewById(getResId("hero_card", "id")), btnSettings}) {
            if (card != null) com.taskmanager.utils.UiUtils.pressable(card);
        }
        View seeAll = findViewById(getResId("tv_see_all", "id"));
        if (seeAll != null) seeAll.setOnClickListener(v -> startActivity(new Intent(this, TasksActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
        applyTheme();
    }

    @SuppressLint("DiscouragedApi")
    private int getLayoutId() {
        return getResources().getIdentifier("activity_main", "layout", getPackageName());
    }

    private void initServices() {
        taskService = TaskService.getInstance(this);
        noteService = NoteService.getInstance(this);
        settingsService = SettingsService.getInstance(this);
        soundService = SoundService.getInstance(this);
    }

    private void initViews() {
        rootLayout = findViewById(getResId("root_layout", "id"));
        tvAppName = findViewById(getResId("tv_app_name", "id"));
        tvAppSubtitle = findViewById(getResId("tv_app_subtitle", "id"));
        btnSettings = findViewById(getResId("btn_settings", "id"));

        // Stat cards
        cardPending = findViewById(getResId("card_pending", "id"));
        cardCompleted = findViewById(getResId("card_completed", "id"));
        cardUrgent = findViewById(getResId("card_urgent", "id"));
        cardToday = findViewById(getResId("card_today", "id"));

        tvPendingCount = findViewById(getResId("tv_pending_count", "id"));
        tvCompletedCount = findViewById(getResId("tv_completed_count", "id"));
        tvUrgentCount = findViewById(getResId("tv_urgent_count", "id"));
        tvTodayCount = findViewById(getResId("tv_today_count", "id"));

        // Navigation cards
        cardTasks = findViewById(getResId("card_tasks", "id"));
        cardNotes = findViewById(getResId("card_notes", "id"));
        cardReports = findViewById(getResId("card_reports", "id"));

        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        tvAppName.setText(hour >= 5 && hour < 12 ? com.taskmanager.R.string.greeting_morning
                : hour >= 12 && hour < 18 ? com.taskmanager.R.string.greeting_afternoon
                : com.taskmanager.R.string.greeting_evening);
        tvAppSubtitle.setText(com.taskmanager.R.string.app_subtitle);
    }

    @Override
    protected void applyTheme() {
        rootLayout.setBackgroundColor(getBackgroundColor());
        // The hero card carries the accent colour of the chosen theme
        // The hero stays dark; the theme accent shows in the ring
        android.widget.ProgressBar ring = findViewById(getResId("progress_tasks", "id"));
        if (ring != null) {
            ring.setProgressTintList(android.content.res.ColorStateList.valueOf(
                    com.taskmanager.utils.UiUtils.lighten(getPrimaryColor(), 0.35f)));
        }
    }

    private void setupClickListeners() {
        btnSettings.setOnClickListener(v -> {
            soundService.playButtonSound();
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        cardTasks.setOnClickListener(v -> {
            soundService.playButtonSound();
            startActivity(new Intent(MainActivity.this, TasksActivity.class));
        });

        cardNotes.setOnClickListener(v -> {
            soundService.playButtonSound();
            startActivity(new Intent(MainActivity.this, NotesActivity.class));
        });

        cardReports.setOnClickListener(v -> {
            soundService.playButtonSound();
            startActivity(new Intent(MainActivity.this, ReportsActivity.class));
        });
    }

    private void loadStatistics() {
        int pendingCount = taskService.getTotalTasksCount() - taskService.getCompletedTasksCount();
        int completedCount = taskService.getCompletedTasksCount();
        int urgentCount = taskService.getUrgentTasksCount();
        int todayCount = taskService.getTodayTasksCount();

        com.taskmanager.utils.UiUtils.countUp(tvPendingCount, pendingCount, "");
        com.taskmanager.utils.UiUtils.countUp(tvCompletedCount, completedCount, "");
        com.taskmanager.utils.UiUtils.countUp(tvUrgentCount, urgentCount, "");
        com.taskmanager.utils.UiUtils.countUp(tvTodayCount, todayCount, "");

        int total = taskService.getTotalTasksCount();
        int percent = total == 0 ? 0 : Math.round(completedCount * 100f / total);
        android.widget.ProgressBar progress = findViewById(getResId("progress_tasks", "id"));
        TextView tvPercent = findViewById(getResId("tv_progress_percent", "id"));
        TextView tvProgress = findViewById(getResId("tv_progress_text", "id"));
        if (progress != null) {
            progress.setMax(1000);
            android.animation.ObjectAnimator ring = android.animation.ObjectAnimator.ofInt(progress, "progress", 0, percent * 10);
            ring.setDuration(1100);
            ring.setStartDelay(250);
            ring.setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f));
            ring.start();
        }
        if (tvPercent != null) com.taskmanager.utils.UiUtils.countUp(tvPercent, percent, "%");
        if (tvProgress != null) tvProgress.setText(getString(com.taskmanager.R.string.progress_text, completedCount, total));

        loadUpcoming();
        buildWeekStrip();

        TextView tvDate = findViewById(getResId("tv_today_date", "id"));
        if (tvDate != null) {
            tvDate.setText(new java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault())
                    .format(new java.util.Date()));
        }
    }

    private void buildWeekStrip() {
        android.widget.LinearLayout strip = findViewById(getResId("week_strip", "id"));
        if (strip == null) return;
        strip.removeAllViews();
        java.util.Calendar day = java.util.Calendar.getInstance();
        int today = day.get(java.util.Calendar.DAY_OF_YEAR);
        day.setFirstDayOfWeek(java.util.Calendar.MONDAY);
        day.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY);
        java.text.SimpleDateFormat dow = new java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault());
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 7; i++) {
            boolean isToday = day.get(java.util.Calendar.DAY_OF_YEAR) == today;
            android.widget.LinearLayout cell = new android.widget.LinearLayout(this);
            cell.setOrientation(android.widget.LinearLayout.VERTICAL);
            cell.setGravity(android.view.Gravity.CENTER);
            int pad = Math.round(10 * density);
            cell.setPadding(0, pad, 0, pad);
            android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(0,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMarginStart(i == 0 ? 0 : Math.round(6 * density));
            cell.setLayoutParams(lp);
            if (isToday) {
                com.taskmanager.utils.UiUtils.rounded(cell, getPrimaryColor(), 16);
                cell.setElevation(6 * density);
            } else {
                cell.setBackgroundResource(com.taskmanager.R.drawable.bg_day);
            }
            TextView name = new TextView(this);
            name.setText(dow.format(day.getTime()));
            name.setTextSize(11);
            name.setTextColor(isToday ? 0xCCFFFFFF : 0xFF64748B);
            TextView num = new TextView(this);
            num.setText(String.valueOf(day.get(java.util.Calendar.DAY_OF_MONTH)));
            num.setTextSize(17);
            num.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(this, com.taskmanager.R.font.jakarta_bold));
            num.setTextColor(isToday ? 0xFFFFFFFF : 0xFF0F172A);
            for (TextView tv : new TextView[]{name, num}) {
                tv.setGravity(android.view.Gravity.CENTER);
                tv.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            cell.addView(name);
            cell.addView(num);
            strip.addView(cell);
            day.add(java.util.Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void loadUpcoming() {
        androidx.recyclerview.widget.RecyclerView rv = findViewById(getResId("rv_upcoming", "id"));
        TextView empty = findViewById(getResId("tv_upcoming_empty", "id"));
        if (rv == null) return;
        java.util.List<com.taskmanager.models.Task> open = new java.util.ArrayList<>();
        for (com.taskmanager.models.Task t : taskService.getAllTasks()) {
            if (!t.isDone()) open.add(t);
        }
        open.sort((a, b) -> {
            String da = a.getDueDate() == null || a.getDueDate().isEmpty() ? "9999" : a.getDueDate();
            String db = b.getDueDate() == null || b.getDueDate().isEmpty() ? "9999" : b.getDueDate();
            return da.compareTo(db);
        });
        java.util.List<com.taskmanager.models.Task> next = new java.util.ArrayList<>(open.subList(0, Math.min(2, open.size())));
        rv.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        rv.setAdapter(new com.taskmanager.adapters.TaskAdapter(this, next, new com.taskmanager.adapters.TaskAdapter.OnTaskListener() {
            @Override
            public void onTaskClick(com.taskmanager.models.Task task) {
                Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                intent.putExtra(Constants.KEY_TASK, task);
                intent.putExtra(Constants.KEY_IS_EDIT, true);
                startActivity(intent);
            }

            @Override
            public void onTaskLongClick(com.taskmanager.models.Task task) { }

            @Override
            public void onTaskChecked(com.taskmanager.models.Task task, boolean isChecked) {
                task.setDone(isChecked);
                taskService.updateTask(task);
                rv.postDelayed(MainActivity.this::loadStatistics, 350);
            }
        }, getPrimaryColor(), getSecondaryColor(), getBackgroundColor()));
        rv.scheduleLayoutAnimation();
        rv.setVisibility(next.isEmpty() ? View.GONE : View.VISIBLE);
        if (empty != null) empty.setVisibility(next.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @SuppressLint("DiscouragedApi")
    private int getResId(String name, String type) {
        return getResources().getIdentifier(name, type, getPackageName());
    }
}