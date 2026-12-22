package com.taskmanager.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Reminder implements Serializable {
    
    private int id;
    private int taskId;
    private String reminderTime;
    private boolean isTriggered;
    private String createdAt;
    
    // Constructors
    public Reminder() {
        this.createdAt = getCurrentDateTime();
        this.isTriggered = false;
    }
    
    public Reminder(int taskId, String reminderTime) {
        this();
        this.taskId = taskId;
        this.reminderTime = reminderTime;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getTaskId() {
        return taskId;
    }
    
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }
    
    public String getReminderTime() {
        return reminderTime;
    }
    
    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }

    public boolean isTriggered() {
        return isTriggered;
    }
    
    public void setTriggered(boolean triggered) {
        isTriggered = triggered;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    // Helper methods
    public long getReminderTimeInMillis() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date date = sdf.parse(reminderTime);
            return date != null ? date.getTime() : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean isPast() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date reminderDate = sdf.parse(reminderTime);
            Date now = new Date();
            return reminderDate != null && reminderDate.before(now);
        } catch (Exception e) {
            return false;
        }
    }
    
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        return sdf.format(new Date());
    }
    
    @Override
    public String toString() {
        return "Reminder{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", reminderTime='" + reminderTime + '\'' +
                ", isTriggered=" + isTriggered +
                '}';
    }
}