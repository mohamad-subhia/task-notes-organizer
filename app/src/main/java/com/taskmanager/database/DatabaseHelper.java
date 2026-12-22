package com.taskmanager.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static DatabaseHelper instance;
    
    private DatabaseHelper(Context context) {
        super(context, DatabaseContract.DATABASE_NAME, null, DatabaseContract.DATABASE_VERSION);
    }
    
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create all tables
        db.execSQL(DatabaseContract.UsersEntry.CREATE_TABLE);
        db.execSQL(DatabaseContract.TasksEntry.CREATE_TABLE);
        db.execSQL(DatabaseContract.NotesEntry.CREATE_TABLE);
        db.execSQL(DatabaseContract.RemindersEntry.CREATE_TABLE);
        db.execSQL(DatabaseContract.SettingsEntry.CREATE_TABLE);
        
        // Insert default user
        db.execSQL("INSERT INTO " + DatabaseContract.UsersEntry.TABLE_NAME + 
                   " (" + DatabaseContract.UsersEntry.COLUMN_NAME + ", " +
                   DatabaseContract.UsersEntry.COLUMN_CREATED_AT + ") " +
                   "VALUES ('Default user', datetime('now'))");
        
        // Insert default settings
        db.execSQL("INSERT INTO " + DatabaseContract.SettingsEntry.TABLE_NAME + 
                   " (" + DatabaseContract.SettingsEntry.COLUMN_THEME_INDEX + ", " +
                   DatabaseContract.SettingsEntry.COLUMN_SOUND_ENABLED + ") " +
                   "VALUES (0, 1)");
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop all tables
        db.execSQL(DatabaseContract.UsersEntry.DROP_TABLE);
        db.execSQL(DatabaseContract.TasksEntry.DROP_TABLE);
        db.execSQL(DatabaseContract.NotesEntry.DROP_TABLE);
        db.execSQL(DatabaseContract.RemindersEntry.DROP_TABLE);
        db.execSQL(DatabaseContract.SettingsEntry.DROP_TABLE);
        
        // Recreate tables
        onCreate(db);
    }
    
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}