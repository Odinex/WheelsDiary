package com.kp.wheelsdiary;

import com.kp.wheelsdiary.dto.Wheel;
import com.kp.wheelsdiary.dto.WheelTask;
import com.kp.wheelsdiary.enums.TaskTypeEnum;
import com.kp.wheelsdiary.service.WheelTaskService;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class WheelTaskServiceTest {

    private WheelTask taskScheduledInDays(int days, long id) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, days);
        return new WheelTask(cal.getTime(), TaskTypeEnum.ENGINE_OIL_CHANGE, "details", new Wheel(), id);
    }

    @Test
    public void countUpcomingTasks_countsOnlyTasksDueWithinSevenDays() {
        List<WheelTask> tasks = new ArrayList<>();
        tasks.add(taskScheduledInDays(0, 1));
        tasks.add(taskScheduledInDays(3, 2));
        tasks.add(taskScheduledInDays(6, 3));
        tasks.add(taskScheduledInDays(10, 4));
        assertEquals(3, WheelTaskService.countUpcomingTasks(tasks));
    }

    @Test
    public void countUpcomingTasks_ignoresTasksWithNullScheduledDate() {
        List<WheelTask> tasks = new ArrayList<>();
        tasks.add(new WheelTask(null, TaskTypeEnum.OTHER, "other type", "details", new Wheel(), 5));
        assertEquals(0, WheelTaskService.countUpcomingTasks(tasks));
    }

    @Test
    public void countUpcomingTasks_emptyListReturnsZero() {
        assertEquals(0, WheelTaskService.countUpcomingTasks(new ArrayList<WheelTask>()));
    }
}
