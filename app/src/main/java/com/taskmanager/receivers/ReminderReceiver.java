package com.taskmanager.receivers;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import androidx.core.app.NotificationCompat;

import com.taskmanager.activities.MainActivity;
import com.taskmanager.models.Task;
import com.taskmanager.services.ReminderService;
import com.taskmanager.services.TaskService;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int reminderId = intent.getIntExtra("reminder_id", -1);
        int taskId = intent.getIntExtra("task_id", -1);

        if (reminderId != -1 && taskId != -1) {
            showNotification(context, taskId);

            // Mark reminder as triggered
            ReminderService reminderService = ReminderService.getInstance(context);
            reminderService.markAsTriggered(reminderId);
        }
    }

    private void showNotification(Context context, int taskId) {
        TaskService taskService = TaskService.getInstance(context);
        Task task = taskService.getTask(taskId);

        if (task == null) {
            return;
        }

        // Create intent to open MainActivity when notification is clicked
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("task_id", taskId);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, taskId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, ReminderService.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(context.getString(com.taskmanager.R.string.notification_title))
                .setContentText(task.getTitle())
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(task.getDescription() != null ? task.getDescription() : task.getTitle()))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setVibrate(new long[]{0, 500, 250, 500});

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(taskId, builder.build());
        }
    }
}