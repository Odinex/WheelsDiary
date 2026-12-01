package com.kp.wheelsdiary.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.kp.wheelsdiary.MainActivity;
import com.kp.wheelsdiary.R;
import com.kp.wheelsdiary.dto.WheelTask;
import com.kp.wheelsdiary.enums.TaskTypeEnum;

import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public final class NotificationHelper {

    public static final String CHANNEL_SUMMARY = "upcoming_tasks";
    public static final String CHANNEL_TASK_REMINDER = "task_reminders";

    private static final AtomicInteger nextNotificationId = new AtomicInteger(1000);

    private NotificationHelper() {
    }

    public static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager == null) {
                return;
            }
            NotificationChannel summaryChannel = new NotificationChannel(CHANNEL_SUMMARY, "Upcoming tasks", NotificationManager.IMPORTANCE_DEFAULT);
            summaryChannel.setDescription("Summary of car tasks due in the next 7 days");
            NotificationChannel reminderChannel = new NotificationChannel(CHANNEL_TASK_REMINDER, "Task reminders", NotificationManager.IMPORTANCE_HIGH);
            reminderChannel.setDescription("Reminders for individual scheduled car tasks");
            notificationManager.createNotificationChannel(summaryChannel);
            notificationManager.createNotificationChannel(reminderChannel);
        }
    }

    public static void postSummaryNotification(Context context, int upcomingCount) {
        createNotificationChannels(context);
        String text = "Your cars have " + upcomingCount + " upcoming task";
        text += upcomingCount > 1 ? "s." : ".";
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_SUMMARY)
                .setSmallIcon(R.drawable.ic_car_for_notifi)
                .setContentTitle("Reminder for car tasks")
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(openAppIntent(context))
                .setAutoCancel(true);
        NotificationManagerCompat.from(context).notify(nextNotificationId.getAndIncrement(), builder.build());
    }

    public static void postTaskReminderNotification(Context context, WheelTask task) {
        createNotificationChannels(context);
        String title;
        if (task.getTaskType() == TaskTypeEnum.OTHER && task.getOtherTaskType() != null) {
            title = task.getOtherTaskType();
        } else if (task.getTaskType() != null) {
            title = task.getTaskType().name();
        } else {
            title = "Car task";
        }
        String wheelName = task.getWheel() != null && task.getWheel().getName() != null ? task.getWheel().getName() : "";
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(task.getDateScheduled());
        String text = wheelName + " - " + date + (task.getDetails() != null && !task.getDetails().isEmpty() ? " - " + task.getDetails() : "");
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_TASK_REMINDER)
                .setSmallIcon(R.drawable.ic_car_for_notifi)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(openAppIntent(context))
                .setAutoCancel(true);
        NotificationManagerCompat.from(context).notify(nextNotificationId.getAndIncrement(), builder.build());
    }

    private static PendingIntent openAppIntent(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
