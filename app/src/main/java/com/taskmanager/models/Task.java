package com.taskmanager.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Task implements Serializable {

    // Priority constants
    public static final int PRIORITY_NORMAL = 0;
    public static final int PRIORITY_IMPORTANT = 1;
    public static final int PRIORITY_URGENT = 2;

    private int id;
    private String title;
    private String description;
    private int priority;
    private String dueDate;
    private boolean isDone;
    private String createdAt;
    private String updatedAt;
    private int userId;

    // Constructors
    public Task() {
        this.createdAt = getCurrentDateTime();
        this.updatedAt = getCurrentDateTime();
        this.isDone = false;
        this.priority = PRIORITY_NORMAL;
    }

    public Task(String title, String description, int priority, String dueDate) {
        this();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = getCurrentDateTime();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = getCurrentDateTime();
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
        this.updatedAt = getCurrentDateTime();
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
        this.updatedAt = getCurrentDateTime();
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
        this.updatedAt = getCurrentDateTime();
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Helper methods
    public String getPriorityText(android.content.Context context) {
        switch (priority) {
            case PRIORITY_IMPORTANT:
                return context.getString(com.taskmanager.R.string.priority_important);
            case PRIORITY_URGENT:
                return context.getString(com.taskmanager.R.string.priority_urgent);
            default:
                return context.getString(com.taskmanager.R.string.priority_normal);
        }
    }

    public int getPriorityColor() {
        switch (priority) {
            case PRIORITY_IMPORTANT:
                return 0xFFB45309;
            case PRIORITY_URGENT:
                return 0xFFDC2626;
            default:
                return 0xFF475569;
        }
    }

    public boolean isOverdue() {
        if (dueDate == null || dueDate.isEmpty() || isDone) {
            return false;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date due = sdf.parse(dueDate);
            Date now = new Date();
            return due != null && due.before(now);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isDueToday() {
        if (dueDate == null || dueDate.isEmpty()) {
            return false;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String todayStr = sdf.format(new Date());
            String dueDateStr = dueDate.substring(0, 10);
            return todayStr.equals(dueDateStr);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        return sdf.format(new Date());
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", priority=" + priority +
                ", isDone=" + isDone +
                ", dueDate='" + dueDate + '\'' +
                '}';
    }
}