package com.taskmanager.services;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.taskmanager.database.DatabaseContract;
import com.taskmanager.database.DatabaseHelper;
import com.taskmanager.models.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskService {
    
    private DatabaseHelper dbHelper;
    private static TaskService instance;
    
    private TaskService(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }
    
    public static synchronized TaskService getInstance(Context context) {
        if (instance == null) {
            instance = new TaskService(context.getApplicationContext());
        }
        return instance;
    }
    
    // Create
    public long addTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(DatabaseContract.TasksEntry.COLUMN_TITLE, task.getTitle());
        values.put(DatabaseContract.TasksEntry.COLUMN_DESCRIPTION, task.getDescription());
        values.put(DatabaseContract.TasksEntry.COLUMN_PRIORITY, task.getPriority());
        values.put(DatabaseContract.TasksEntry.COLUMN_DUE_DATE, task.getDueDate());
        values.put(DatabaseContract.TasksEntry.COLUMN_IS_DONE, task.isDone() ? 1 : 0);
        values.put(DatabaseContract.TasksEntry.COLUMN_CREATED_AT, task.getCreatedAt());
        values.put(DatabaseContract.TasksEntry.COLUMN_UPDATED_AT, task.getUpdatedAt());
        values.put(DatabaseContract.TasksEntry.COLUMN_USER_ID, 1); // Default user
        
        return db.insert(DatabaseContract.TasksEntry.TABLE_NAME, null, values);
    }
    
    // Read
    public Task getTask(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
            DatabaseContract.TasksEntry.TABLE_NAME,
            null,
            DatabaseContract.TasksEntry._ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null
        );
        
        Task task = null;
        if (cursor != null && cursor.moveToFirst()) {
            task = getTaskFromCursor(cursor);
            cursor.close();
        }
        
        return task;
    }
    
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseContract.TasksEntry.TABLE_NAME,
            null, null, null, null, null,
            DatabaseContract.TasksEntry.COLUMN_CREATED_AT + " DESC"
        );
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                tasks.add(getTaskFromCursor(cursor));
            }
            cursor.close();
        }
        
        return tasks;
    }
    
    public List<Task> getTasksByPriority(int priority) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseContract.TasksEntry.TABLE_NAME,
            null,
            DatabaseContract.TasksEntry.COLUMN_PRIORITY + "=?",
            new String[]{String.valueOf(priority)},
            null, null,
            DatabaseContract.TasksEntry.COLUMN_CREATED_AT + " DESC"
        );
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                tasks.add(getTaskFromCursor(cursor));
            }
            cursor.close();
        }
        
        return tasks;
    }

    public List<Task> getCompletedTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseContract.TasksEntry.TABLE_NAME,
            null,
            DatabaseContract.TasksEntry.COLUMN_IS_DONE + "=?",
            new String[]{"1"},
            null, null,
            DatabaseContract.TasksEntry.COLUMN_UPDATED_AT + " DESC"
        );
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                tasks.add(getTaskFromCursor(cursor));
            }
            cursor.close();
        }
        
        return tasks;
    }
    
    public List<Task> searchTasks(String query) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String selection = DatabaseContract.TasksEntry.COLUMN_TITLE + " LIKE ? OR " +
                          DatabaseContract.TasksEntry.COLUMN_DESCRIPTION + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%", "%" + query + "%"};
        
        Cursor cursor = db.query(
            DatabaseContract.TasksEntry.TABLE_NAME,
            null, selection, selectionArgs, null, null,
            DatabaseContract.TasksEntry.COLUMN_CREATED_AT + " DESC"
        );
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                tasks.add(getTaskFromCursor(cursor));
            }
            cursor.close();
        }
        
        return tasks;
    }
    
    // Update
    public int updateTask(Task task) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(DatabaseContract.TasksEntry.COLUMN_TITLE, task.getTitle());
        values.put(DatabaseContract.TasksEntry.COLUMN_DESCRIPTION, task.getDescription());
        values.put(DatabaseContract.TasksEntry.COLUMN_PRIORITY, task.getPriority());
        values.put(DatabaseContract.TasksEntry.COLUMN_DUE_DATE, task.getDueDate());
        values.put(DatabaseContract.TasksEntry.COLUMN_IS_DONE, task.isDone() ? 1 : 0);
        values.put(DatabaseContract.TasksEntry.COLUMN_UPDATED_AT, task.getUpdatedAt());
        
        return db.update(
            DatabaseContract.TasksEntry.TABLE_NAME,
            values,
            DatabaseContract.TasksEntry._ID + "=?",
            new String[]{String.valueOf(task.getId())}
        );
    }
    
    // Delete
    public int deleteTask(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // Delete associated reminders first
        db.delete(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            DatabaseContract.RemindersEntry.COLUMN_TASK_ID + "=?",
            new String[]{String.valueOf(id)}
        );
        
        return db.delete(
            DatabaseContract.TasksEntry.TABLE_NAME,
            DatabaseContract.TasksEntry._ID + "=?",
            new String[]{String.valueOf(id)}
        );
    }
    
    // Statistics
    public int getTotalTasksCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + DatabaseContract.TasksEntry.TABLE_NAME, null
        );
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }
    
    public int getCompletedTasksCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + DatabaseContract.TasksEntry.TABLE_NAME +
            " WHERE " + DatabaseContract.TasksEntry.COLUMN_IS_DONE + "=1", null
        );
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }
    
    public int getUrgentTasksCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + DatabaseContract.TasksEntry.TABLE_NAME +
            " WHERE " + DatabaseContract.TasksEntry.COLUMN_PRIORITY + "=2 AND " +
            DatabaseContract.TasksEntry.COLUMN_IS_DONE + "=0", null
        );
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }
    
    public int getTodayTasksCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT COUNT(*) FROM " + DatabaseContract.TasksEntry.TABLE_NAME +
            " WHERE DATE(" + DatabaseContract.TasksEntry.COLUMN_DUE_DATE + ") = DATE('now')", null
        );
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }
    
    // Helper method
    private Task getTaskFromCursor(Cursor cursor) {
        Task task = new Task();
        task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry._ID)));
        task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_TITLE)));
        task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_DESCRIPTION)));
        task.setPriority(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_PRIORITY)));
        task.setDueDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_DUE_DATE)));
        task.setDone(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_IS_DONE)) == 1);
        task.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_CREATED_AT)));
        task.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_UPDATED_AT)));
        task.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.TasksEntry.COLUMN_USER_ID)));
        return task;
    }
}