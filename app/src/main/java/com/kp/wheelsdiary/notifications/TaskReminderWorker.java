package com.kp.wheelsdiary.notifications;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.kp.wheelsdiary.dto.WheelTask;
import com.kp.wheelsdiary.service.WheelTaskService;

import java.util.List;

public class TaskReminderWorker extends Worker {

    private static final String TASK_ID_INPUT = "taskId";
    private static final long GRACE_PERIOD_MILLIS = 24L * 60L * 60L * 1000L;

    public TaskReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Data input = getInputData();
        long taskId = input.getLong(TASK_ID_INPUT, -1L);
        if (taskId <= 0) {
            return Result.success();
        }
        List<WheelTask> tasks = WheelTaskService.fetchTasksFromServer(getApplicationContext());
        for (WheelTask task : tasks) {
            if (task.getId() == taskId && task.getDateScheduled() != null) {
                long now = System.currentTimeMillis();
                if (task.getDateScheduled().getTime() >= now - GRACE_PERIOD_MILLIS) {
                    NotificationHelper.postTaskReminderNotification(getApplicationContext(), task);
                }
                return Result.success();
            }
        }
        return Result.success();
    }
}
