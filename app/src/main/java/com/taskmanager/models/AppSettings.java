package com.taskmanager.models;

import java.io.Serializable;

public class AppSettings implements Serializable {
    
    public static final int THEME_CLASSIC = 0;
    public static final int THEME_TEAL = 1;
    public static final int THEME_SUNSET = 2;
    
    private int id;
    private int themeIndex;
    private boolean soundEnabled;
    
    // Constructors
    public AppSettings(int themeIndex, boolean soundEnabled) {
        this.themeIndex = themeIndex;
        this.soundEnabled = soundEnabled;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getThemeIndex() {
        return themeIndex;
    }
    
    public void setThemeIndex(int themeIndex) {
        this.themeIndex = themeIndex;
    }
    
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
    
    public void setSoundEnabled(boolean soundEnabled) {
        this.soundEnabled = soundEnabled;
    }
    

    
    @Override
    public String toString() {
        return "AppSettings{" +
                "id=" + id +
                ", themeIndex=" + themeIndex +
                ", soundEnabled=" + soundEnabled +
                '}';
    }
}