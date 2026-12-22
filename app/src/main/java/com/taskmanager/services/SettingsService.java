package com.taskmanager.services;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.taskmanager.database.DatabaseContract;
import com.taskmanager.database.DatabaseHelper;
import com.taskmanager.models.AppSettings;

public class SettingsService {
    
    private DatabaseHelper dbHelper;
    private static SettingsService instance;
    
    private SettingsService(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }
    
    public static synchronized SettingsService getInstance(Context context) {
        if (instance == null) {
            instance = new SettingsService(context.getApplicationContext());
        }
        return instance;
    }
    
    // Get settings
    public AppSettings getSettings() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
            DatabaseContract.SettingsEntry.TABLE_NAME,
            null,
            null, null, null, null, null
        );
        
        AppSettings settings = new AppSettings(1, true);
        if (cursor != null && cursor.moveToFirst()) {
            settings = getSettingsFromCursor(cursor);
            cursor.close();
        }
        
        return settings;
    }
    
    // Update settings
    public int updateSettings(AppSettings settings) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(DatabaseContract.SettingsEntry.COLUMN_THEME_INDEX, settings.getThemeIndex());
        values.put(DatabaseContract.SettingsEntry.COLUMN_SOUND_ENABLED, settings.isSoundEnabled() ? 1 : 0);
        
        // Check if settings exist
        Cursor cursor = db.query(
            DatabaseContract.SettingsEntry.TABLE_NAME,
            new String[]{DatabaseContract.SettingsEntry._ID},
            null, null, null, null, null
        );
        
        int result;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            result = db.update(
                DatabaseContract.SettingsEntry.TABLE_NAME,
                values,
                DatabaseContract.SettingsEntry._ID + "=?",
                new String[]{String.valueOf(id)}
            );
            cursor.close();
        } else {
            result = (int) db.insert(DatabaseContract.SettingsEntry.TABLE_NAME, null, values);
        }
        
        return result;
    }
    
    // Check if sound is enabled
    public boolean isSoundEnabled() {
        return getSettings().isSoundEnabled();
    }
    
    // Helper method
    private AppSettings getSettingsFromCursor(Cursor cursor) {
        AppSettings settings = new AppSettings(1, true);
        settings.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.SettingsEntry._ID)));
        settings.setThemeIndex(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.SettingsEntry.COLUMN_THEME_INDEX)));
        settings.setSoundEnabled(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.SettingsEntry.COLUMN_SOUND_ENABLED)) == 1);
        return settings;
    }
}