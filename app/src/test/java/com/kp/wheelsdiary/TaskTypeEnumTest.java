package com.kp.wheelsdiary;

import com.kp.wheelsdiary.enums.TaskTypeEnum;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TaskTypeEnumTest {

    @Test
    public void taskTypeArray_startsWithPlaceholderAndContainsAllValues() {
        String[] array = TaskTypeEnum.getTaskTypeArray();
        assertEquals(TaskTypeEnum.values().length + 1, array.length);
        assertEquals("Select a task type...", array[0]);
        for (int i = 0; i < TaskTypeEnum.values().length; i++) {
            assertEquals(TaskTypeEnum.values()[i].name(), array[i + 1]);
        }
    }
}
