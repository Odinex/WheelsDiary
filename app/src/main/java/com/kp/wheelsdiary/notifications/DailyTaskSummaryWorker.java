package com.kp.wheelsdiary.notifications;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.kp.wheelsdiary.dto.WheelTask;
import com.kp.wheelsdiary.service.WheelTaskService;

import java.util.List;

public class DailyTaskSummaryWorker extends Worker {

    public DailyTaskSummaryWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        List<WheelTask> tasks = WheelTaskService.fetchTasksFromServer(getApplicationContext());
        int upcoming = WheelTaskService.countUpcomingTasks(tasks);
        if (upcoming > 0) {
            NotificationHelper.postSummaryNotification(getApplicationContext(), upcoming);
        }
        return Result.success();
    }
}
