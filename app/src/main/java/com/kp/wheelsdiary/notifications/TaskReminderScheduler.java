package com.kp.wheelsdiary.notifications;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.kp.wheelsdiary.dto.WheelTask;

import java.util.concurrent.TimeUnit;

public final class TaskReminderScheduler {

    public static final String PREF_REMINDER_LEAD_DAYS = "reminder_lead_days";
    public static final long DEFAULT_LEAD_DAYS = 1L;
    public static final long[] LEAD_DAY_OPTIONS = {0L, 1L, 3L, 7L};

    private static final String DAILY_SUMMARY_WORK = "daily_task_summary";
    private static final String TASK_ID_INPUT = "taskId";

    private TaskReminderScheduler() {
    }

    public static void scheduleDailySummary(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(DailyTaskSummaryWorker.class, 24, TimeUnit.HOURS)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(DAILY_SUMMARY_WORK, ExistingPeriodicWorkPolicy.KEEP, request);
    }

    public static void scheduleTaskReminder(Context context, WheelTask task) {
        if (task == null || task.getDateScheduled() == null || task.getId() <= 0) {
            return;
        }
        long triggerAtMillis = task.getDateScheduled().getTime() - TimeUnit.DAYS.toMillis(getLeadDays(context));
        long delayMillis = Math.max(0L, triggerAtMillis - System.currentTimeMillis());
        Data input = new Data.Builder().putLong(TASK_ID_INPUT, task.getId()).build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(TaskReminderWorker.class)
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(taskWorkName(task.getId()), ExistingWorkPolicy.REPLACE, request);
    }

    public static void cancelTaskReminder(Context context, long taskId) {
        WorkManager.getInstance(context).cancelUniqueWork(taskWorkName(taskId));
    }

    public static void cancelAll(Context context) {
        WorkManager.getInstance(context).cancelAllWork();
    }

    public static long getLeadDays(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return prefs.getLong(PREF_REMINDER_LEAD_DAYS, DEFAULT_LEAD_DAYS);
    }

    public static void setLeadDays(Context context, long leadDays) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putLong(PREF_REMINDER_LEAD_DAYS, leadDays)
                .apply();
    }

    public static int leadDaysToIndex(long leadDays) {
        for (int i = 0; i < LEAD_DAY_OPTIONS.length; i++) {
            if (LEAD_DAY_OPTIONS[i] == leadDays) {
                return i;
            }
        }
        return 1;
    }

    private static String taskWorkName(long taskId) {
        return "task_reminder_" + taskId;
    }
}
