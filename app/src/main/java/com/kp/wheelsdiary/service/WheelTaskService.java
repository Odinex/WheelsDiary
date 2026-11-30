package com.kp.wheelsdiary.service;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.kp.wheelsdiary.dto.WheelTask;
import com.kp.wheelsdiary.enums.WheelTaskRequests;
import com.kp.wheelsdiary.http.WheelTaskHttpClient;
import com.kp.wheelsdiary.tasks.WheelTasksAsyncTask;
import com.kp.wheelsdiary.ui.login.SaveSharedPreference;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class WheelTaskService {
    private static List<WheelTask> wheelTasks = new ArrayList<>();

    private static int nextId = 1;
    // Creates the json object which will manage the information received


    public static int getNextId() {
        return nextId++;
    }

    public static List<WheelTask> getWheelTasks(Context ctx) throws ExecutionException, InterruptedException {
        // Instantiate the RequestQueue.
        if(wheelTasks.isEmpty()) {
            getWheelTasksByUserId(ctx);
        }

//        if(WheelTaskService.wheelTasks.isEmpty()) {
//            for(Wheel wheel : WheelService.getWheels()) {
//                for (int i = 0; i < 4; i++) {
//                    TaskTypeEnum value = TaskTypeEnum.values()[i];
//                    WheelTask wheelTask;
//                    if (value != TaskTypeEnum.OTHER) {
//                        wheelTask = new WheelTask(scheduleDateAfterMonths(i), value, "task for " + wheel.getName(), wheel,getNextId());
//                    } else {
//                        wheelTask = new WheelTask(scheduleDateAfterMonths(i), value, "otherType","task for " + wheel.getName(), wheel,getNextId());
//                    }
//                    saveTask(wheelTask);
//                }
//            }
//        }
        return WheelTaskService.wheelTasks;
    }

    private static Gson newDateGson() {
        GsonBuilder builder = new GsonBuilder();

        // Register an adapter to manage the date types as long values
        builder.registerTypeAdapter(Date.class, new JsonDeserializer<Date>() {
            public Date deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws
                    JsonParseException {
                return new Date(json.getAsJsonPrimitive().getAsLong());
            }
        });
        return builder.create();
    }

    private static void getWheelTasksByUserId(Context ctx) throws ExecutionException, InterruptedException {
        if (WheelService.getCurrentUser() != null) {
            WheelTasksAsyncTask wheelTasksAsyncTask = new WheelTasksAsyncTask(WheelTaskRequests.BY_USER_ID,
                    SaveSharedPreference.getUserName(ctx).getId(), new WheelTaskHttpClient());
            String json = wheelTasksAsyncTask.execute().get();
            if (json == null || json.equals("ERROR")) {
                return;
            }
            WheelTask[] wheelTaskArray = newDateGson().fromJson(json, WheelTask[].class);
            if (wheelTaskArray != null) {
                wheelTasks.addAll(Arrays.asList(wheelTaskArray));
            }
        }
    }

    public static List<WheelTask> fetchTasksFromServer(Context ctx) {
        List<WheelTask> result = new ArrayList<>();
        Long userId = SaveSharedPreference.getUserName(ctx).getId();
        if (userId == null || userId == -1L) {
            return result;
        }
        String json = new WheelTaskHttpClient().getWheelTasksByUserId(String.valueOf(userId));
        if (json == null || json.equals("ERROR")) {
            return result;
        }
        WheelTask[] wheelTaskArray = newDateGson().fromJson(json, WheelTask[].class);
        if (wheelTaskArray != null) {
            result.addAll(Arrays.asList(wheelTaskArray));
        }
        return result;
    }

    private static Date scheduleDateAfterMonths(int i) {
        Calendar instance = Calendar.getInstance();
        instance.setTime(new Date());
        instance.add(Calendar.MONTH, i);
        return instance.getTime();
    }

    public static void saveTask(WheelTask wheelTask) throws Exception {
        WheelTasksAsyncTask save = new WheelTasksAsyncTask(WheelTaskRequests.SAVE,wheelTask,new WheelTaskHttpClient());
        String s = save.execute().get();
        if(s.equals("ERROR")) {
            throw new Exception("Save task failed");
        } else {
            wheelTasks.add(wheelTask);
        }
    }
    public static List<WheelTask> getTasksForWheel(final String wheelName, Context ctx) throws ExecutionException, InterruptedException {
        if (wheelTasks == null || wheelTasks.isEmpty()) {
            getWheelTasksByUserId(ctx);
        }
        List<WheelTask> filtered = new ArrayList<>();
        for (WheelTask wheelTask : wheelTasks) {
            if (wheelTask.getWheel().getName().equals(wheelName)) {
                filtered.add(wheelTask);
            }
        }
        return filtered;

    }

    public static WheelTask getTaskById(Long taskId) throws Exception {
        for (WheelTask current : wheelTasks) {
            if (current.getId() == taskId) {
                return current;
            }
        }
        throw new Exception("Task not found for id " + taskId);
    }

    public static void updateTask(WheelTask currentWheelTask) throws Exception {
        WheelTasksAsyncTask save = new WheelTasksAsyncTask(WheelTaskRequests.UPDATE,currentWheelTask,new WheelTaskHttpClient());
        String s = save.execute().get();
        if(s.equals("ERROR")) {
            throw new Exception("Save task failed");
        } else {
            for (int i = 0; i < wheelTasks.size(); i++) {
                if (wheelTasks.get(i).getId() == currentWheelTask.getId()) {
                    wheelTasks.set(i, currentWheelTask);
                }
            }
        }

    }

    public static synchronized void clearTasks() {
        wheelTasks.clear();
    }

    public static void deleteWheelTask(long id) throws Exception {
        WheelTasksAsyncTask save = new WheelTasksAsyncTask(WheelTaskRequests.DELETE,id,new WheelTaskHttpClient());
        String s = save.execute().get();
        if(s.equals("ERROR")) {
            throw new Exception("Save task failed");
        } else {
            wheelTasks.clear();
        }
    }

    public static int countUpcomingTasks() {
        return countUpcomingTasks(wheelTasks);
    }

    public static int countUpcomingTasks(List<WheelTask> tasks) {
        int counter = 0;
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.add(Calendar.DAY_OF_YEAR,7);
        for(WheelTask task : tasks) {
            if(task.getDateScheduled() != null && task.getDateScheduled().before(cal.getTime())) {
                counter++;
            }
        }
        return counter;
    }
}
