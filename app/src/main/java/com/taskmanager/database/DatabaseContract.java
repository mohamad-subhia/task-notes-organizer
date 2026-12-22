package com.taskmanager.database;

import android.provider.BaseColumns;

public final class DatabaseContract {
    
    private DatabaseContract() {}
    
    public static final String DATABASE_NAME = "task_manager.db";
    public static final int DATABASE_VERSION = 1;
    
    // Users Table
    public static class UsersEntry implements BaseColumns {
        public static final String TABLE_NAME = "users";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_CREATED_AT = "created_at";
        
        public static final String CREATE_TABLE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
            _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_CREATED_AT + " TEXT)";
        
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
    
    // Tasks Table
    public static class TasksEntry implements BaseColumns {
        public static final String TABLE_NAME = "tasks";
        public static final String COLUMN_TITLE = "title";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_PRIORITY = "priority";
        public static final String COLUMN_DUE_DATE = "due_date";
        public static final String COLUMN_IS_DONE = "is_done";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";
        public static final String COLUMN_USER_ID = "user_id";
        
        public static final String CREATE_TABLE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
            _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_TITLE + " TEXT NOT NULL, " +
            COLUMN_DESCRIPTION + " TEXT, " +
            COLUMN_PRIORITY + " INTEGER DEFAULT 0, " +
            COLUMN_DUE_DATE + " TEXT, " +
            COLUMN_IS_DONE + " INTEGER DEFAULT 0, " +
            COLUMN_CREATED_AT + " TEXT, " +
            COLUMN_UPDATED_AT + " TEXT, " +
            COLUMN_USER_ID + " INTEGER)";
        
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
    
    // Notes Table
    public static class NotesEntry implements BaseColumns {
        public static final String TABLE_NAME = "notes";
        public static final String COLUMN_NOTE_TEXT = "note_text";
        public static final String COLUMN_TAG = "tag";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";
        public static final String COLUMN_USER_ID = "user_id";
        
        public static final String CREATE_TABLE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
            _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NOTE_TEXT + " TEXT NOT NULL, " +
            COLUMN_TAG + " TEXT, " +
            COLUMN_CREATED_AT + " TEXT, " +
            COLUMN_UPDATED_AT + " TEXT, " +
            COLUMN_USER_ID + " INTEGER)";
        
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
    
    // Reminders Table
    public static class RemindersEntry implements BaseColumns {
        public static final String TABLE_NAME = "reminders";
        public static final String COLUMN_TASK_ID = "task_id";
        public static final String COLUMN_REMINDER_TIME = "reminder_time";
        public static final String COLUMN_IS_TRIGGERED = "is_triggered";
        public static final String COLUMN_CREATED_AT = "created_at";
        
        public static final String CREATE_TABLE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
            _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_TASK_ID + " INTEGER, " +
            COLUMN_REMINDER_TIME + " TEXT, " +
            COLUMN_IS_TRIGGERED + " INTEGER DEFAULT 0, " +
            COLUMN_CREATED_AT + " TEXT)";
        
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
    
    // App Settings Table
    public static class SettingsEntry implements BaseColumns {
        public static final String TABLE_NAME = "app_settings";
        public static final String COLUMN_THEME_INDEX = "theme_index";
        public static final String COLUMN_SOUND_ENABLED = "sound_enabled";
        
        public static final String CREATE_TABLE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
            _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_THEME_INDEX + " INTEGER DEFAULT 0, " +
            COLUMN_SOUND_ENABLED + " INTEGER DEFAULT 1)";
        
        public static final String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
    }
}