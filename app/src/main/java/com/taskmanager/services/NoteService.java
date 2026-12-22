package com.taskmanager.services;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.taskmanager.database.DatabaseContract;
import com.taskmanager.database.DatabaseHelper;
import com.taskmanager.models.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteService {
    
    private DatabaseHelper dbHelper;
    private static NoteService instance;
    
    private NoteService(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }
    
    public static synchronized NoteService getInstance(Context context) {
        if (instance == null) {
            instance = new NoteService(context.getApplicationContext());
        }
        return instance;
    }
    
    // Create
    public long addNote(Note note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(DatabaseContract.NotesEntry.COLUMN_NOTE_TEXT, note.getNoteText());
        values.put(DatabaseContract.NotesEntry.COLUMN_TAG, note.getTag());
        values.put(DatabaseContract.NotesEntry.COLUMN_CREATED_AT, note.getCreatedAt());
        values.put(DatabaseContract.NotesEntry.COLUMN_UPDATED_AT, note.getUpdatedAt());
        values.put(DatabaseContract.NotesEntry.COLUMN_USER_ID, 1); // Default user
        
        return db.insert(DatabaseContract.NotesEntry.TABLE_NAME, null, values);
    }
    
    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        Cursor cursor = db.query(
            DatabaseContract.NotesEntry.TABLE_NAME,
            null, null, null, null, null,
            DatabaseContract.NotesEntry.COLUMN_CREATED_AT + " DESC"
        );
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                notes.add(getNoteFromCursor(cursor));
            }
            cursor.close();
        }
        
        return notes;
    }
    
    public List<Note> searchNotes(String query) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String selection = DatabaseContract.NotesEntry.COLUMN_NOTE_TEXT + " LIKE ? OR " +
                          DatabaseContract.NotesEntry.COLUMN_TAG + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + query + "%", "%" + query + "%"};
        
        Cursor cursor = db.query(
            DatabaseContract.NotesEntry.TABLE_NAME,
            null, selection, selectionArgs, null, null,
            DatabaseContract.NotesEntry.COLUMN_CREATED_AT + " DESC"
        );
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                notes.add(getNoteFromCursor(cursor));
            }
            cursor.close();
        }
        
        return notes;
    }

    
    // Update
    public int updateNote(Note note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(DatabaseContract.NotesEntry.COLUMN_NOTE_TEXT, note.getNoteText());
        values.put(DatabaseContract.NotesEntry.COLUMN_TAG, note.getTag());
        values.put(DatabaseContract.NotesEntry.COLUMN_UPDATED_AT, note.getUpdatedAt());
        
        return db.update(
            DatabaseContract.NotesEntry.TABLE_NAME,
            values,
            DatabaseContract.NotesEntry._ID + "=?",
            new String[]{String.valueOf(note.getId())}
        );
    }
    
    // Delete
    public int deleteNote(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
            DatabaseContract.NotesEntry.TABLE_NAME,
            DatabaseContract.NotesEntry._ID + "=?",
            new String[]{String.valueOf(id)}
        );
    }
    

    // Helper method
    private Note getNoteFromCursor(Cursor cursor) {
        Note note = new Note();
        note.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.NotesEntry._ID)));
        note.setNoteText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.NotesEntry.COLUMN_NOTE_TEXT)));
        note.setTag(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.NotesEntry.COLUMN_TAG)));
        note.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.NotesEntry.COLUMN_CREATED_AT)));
        note.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.NotesEntry.COLUMN_UPDATED_AT)));
        note.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.NotesEntry.COLUMN_USER_ID)));
        return note;
    }
}