package com.taskmanager.utils;

import android.content.Context;
import android.content.pm.ApplicationInfo;

import com.taskmanager.R;
import com.taskmanager.models.Note;
import com.taskmanager.models.Task;
import com.taskmanager.services.NoteService;
import com.taskmanager.services.TaskService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Fills an empty database with sample tasks and notes in the device language.
 * Runs only in debug builds, so release builds always start empty.
 */
public final class DemoData {

    private DemoData() { }

    public static void seedIfEmpty(Context context) {
        boolean debuggable = (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (!debuggable) return;

        TaskService tasks = TaskService.getInstance(context);
        NoteService notes = NoteService.getInstance(context);
        if (tasks.getTotalTasksCount() > 0 || !notes.getAllNotes().isEmpty()) return;

        addTask(context, tasks, R.string.demo_t1, R.string.demo_d1, Task.PRIORITY_URGENT, 0, 14, false);
        addTask(context, tasks, R.string.demo_t2, R.string.demo_d2, Task.PRIORITY_IMPORTANT, 1, 10, false);
        addTask(context, tasks, R.string.demo_t3, R.string.demo_d3, Task.PRIORITY_NORMAL, 3, 9, false);
        addTask(context, tasks, R.string.demo_t4, R.string.demo_d4, Task.PRIORITY_IMPORTANT, -1, 16, true);
        addTask(context, tasks, R.string.demo_t5, R.string.demo_d5, Task.PRIORITY_URGENT, 2, 18, false);

        notes.addNote(new Note(context.getString(R.string.demo_n1), context.getString(R.string.demo_g1)));
        notes.addNote(new Note(context.getString(R.string.demo_n2), context.getString(R.string.demo_g2)));
        notes.addNote(new Note(context.getString(R.string.demo_n3), context.getString(R.string.demo_g3)));
    }

    private static void addTask(Context context, TaskService service, int title, int description,
                                int priority, int dayOffset, int hour, boolean done) {
        Calendar due = Calendar.getInstance();
        due.add(Calendar.DAY_OF_MONTH, dayOffset);
        due.set(Calendar.HOUR_OF_DAY, hour);
        due.set(Calendar.MINUTE, 0);
        due.set(Calendar.SECOND, 0);
        String dueDate = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.US).format(due.getTime());
        Task task = new Task(context.getString(title), context.getString(description), priority, dueDate);
        task.setDone(done);
        service.addTask(task);
    }
}
