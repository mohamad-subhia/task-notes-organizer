package com.taskmanager.services;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;

import com.taskmanager.database.DatabaseContract;
import com.taskmanager.database.DatabaseHelper;
import com.taskmanager.models.Reminder;
import com.taskmanager.receivers.ReminderReceiver;

import java.util.ArrayList;
import java.util.List;

public class ReminderService {
    
    private DatabaseHelper dbHelper;
    private Context context;
    private static ReminderService instance;
    
    public static final String CHANNEL_ID = "task_reminders";
    
    private ReminderService(Context context) {
        this.context = context.getApplicationContext();
        this.dbHelper = DatabaseHelper.getInstance(context);
        createNotificationChannel();
    }
    
    public static synchronized ReminderService getInstance(Context context) {
        if (instance == null) {
            instance = new ReminderService(context.getApplicationContext());
        }
        return instance;
    }
    
    // Create
    public long addReminder(Reminder reminder) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(DatabaseContract.RemindersEntry.COLUMN_TASK_ID, reminder.getTaskId());
        values.put(DatabaseContract.RemindersEntry.COLUMN_REMINDER_TIME, reminder.getReminderTime());
        values.put(DatabaseContract.RemindersEntry.COLUMN_IS_TRIGGERED, reminder.isTriggered() ? 1 : 0);
        values.put(DatabaseContract.RemindersEntry.COLUMN_CREATED_AT, reminder.getCreatedAt());
        
        long id = db.insert(DatabaseContract.RemindersEntry.TABLE_NAME, null, values);
        
        if (id > 0) {
            reminder.setId((int) id);
            scheduleReminder(reminder);
        }
        
        return id;
    }

    // Read
    public Reminder getReminder(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            null,
            DatabaseContract.RemindersEntry._ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null
        );

        Reminder reminder = null;
        if (cursor != null && cursor.moveToFirst()) {
            reminder = getReminderFromCursor(cursor);
            cursor.close();
        }

        return reminder;
    }

    public List<Reminder> getRemindersByTaskId(int taskId) {
        List<Reminder> reminders = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            null,
            DatabaseContract.RemindersEntry.COLUMN_TASK_ID + "=?",
            new String[]{String.valueOf(taskId)},
            null, null,
            DatabaseContract.RemindersEntry.COLUMN_REMINDER_TIME + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                reminders.add(getReminderFromCursor(cursor));
            }
            cursor.close();
        }

        return reminders;
    }

    public List<Reminder> getAllReminders() {
        List<Reminder> reminders = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            null, null, null, null, null,
            DatabaseContract.RemindersEntry.COLUMN_REMINDER_TIME + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                reminders.add(getReminderFromCursor(cursor));
            }
            cursor.close();
        }

        return reminders;
    }

    // Update
    public int updateReminder(Reminder reminder) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DatabaseContract.RemindersEntry.COLUMN_TASK_ID, reminder.getTaskId());
        values.put(DatabaseContract.RemindersEntry.COLUMN_REMINDER_TIME, reminder.getReminderTime());
        values.put(DatabaseContract.RemindersEntry.COLUMN_IS_TRIGGERED, reminder.isTriggered() ? 1 : 0);

        int result = db.update(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            values,
            DatabaseContract.RemindersEntry._ID + "=?",
            new String[]{String.valueOf(reminder.getId())}
        );

        if (result > 0) {
            cancelReminder(reminder.getId());
            if (!reminder.isTriggered()) {
                scheduleReminder(reminder);
            }
        }

        return result;
    }

    // Delete
    public int deleteReminder(int id) {
        cancelReminder(id);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            DatabaseContract.RemindersEntry._ID + "=?",
            new String[]{String.valueOf(id)}
        );
    }

    // Schedule alarm
    public void scheduleReminder(Reminder reminder) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("reminder_id", reminder.getId());
        intent.putExtra("task_id", reminder.getTaskId());
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.getId(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        long triggerTime = reminder.getReminderTimeInMillis();
        
        if (alarmManager != null && triggerTime > System.currentTimeMillis()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                );
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                );
            }
        }
    }
    
    // Cancel alarm
    public void cancelReminder(int reminderId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
    
    // Mark as triggered
    public void markAsTriggered(int reminderId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.RemindersEntry.COLUMN_IS_TRIGGERED, 1);
        
        db.update(
            DatabaseContract.RemindersEntry.TABLE_NAME,
            values,
            DatabaseContract.RemindersEntry._ID + "=?",
            new String[]{String.valueOf(reminderId)}
        );
    }
    
    // Create notification channel
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(com.taskmanager.R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(com.taskmanager.R.string.notification_channel_description));
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
    
    // Helper method
    private Reminder getReminderFromCursor(Cursor cursor) {
        Reminder reminder = new Reminder();
        reminder.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.RemindersEntry._ID)));
        reminder.setTaskId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.RemindersEntry.COLUMN_TASK_ID)));
        reminder.setReminderTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.RemindersEntry.COLUMN_REMINDER_TIME)));
        reminder.setTriggered(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.RemindersEntry.COLUMN_IS_TRIGGERED)) == 1);
        reminder.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.RemindersEntry.COLUMN_CREATED_AT)));
        return reminder;
    }
}