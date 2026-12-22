package com.taskmanager.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Note implements Serializable {
    
    private int id;
    private String noteText;
    private String tag;
    private String createdAt;
    private String updatedAt;
    private int userId;
    
    // Constructors
    public Note() {
        this.createdAt = getCurrentDateTime();
        this.updatedAt = getCurrentDateTime();
    }
    
    public Note(String noteText, String tag) {
        this();
        this.noteText = noteText;
        this.tag = tag;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getNoteText() {
        return noteText;
    }
    
    public void setNoteText(String noteText) {
        this.noteText = noteText;
        this.updatedAt = getCurrentDateTime();
    }
    
    public String getTag() {
        return tag;
    }
    
    public void setTag(String tag) {
        this.tag = tag;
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
    

    
    public String getTagColor() {
        if (tag == null || tag.isEmpty()) {
            return "#64748B";
        }
        
        int hash = tag.hashCode();
        String[] colors = {
            "#4F46E5", "#0F766E", "#BE123C", "#B45309",
            "#7C3AED", "#1D4ED8", "#15803D", "#475569"
        };
        
        return colors[Math.abs(hash) % colors.length];
    }
    
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        return sdf.format(new Date());
    }
    
    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", noteText='" + noteText + '\'' +
                ", tag='" + tag + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}