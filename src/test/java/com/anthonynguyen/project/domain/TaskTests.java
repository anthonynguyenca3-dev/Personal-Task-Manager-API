package com.anthonynguyen.project.domain;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TaskTests {

    @Test
    void shouldDefaultNewTaskToToDo() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        TaskStatus actualStatus = task.getTaskStatus();

        assertEquals(TaskStatus.TO_DO, actualStatus);

    }

    @Test
    void shouldSetTitleWhenTaskIsCreated() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        String actualTitle = task.getTitle();

        assertEquals(title, actualTitle);

    }

    @Test
    void shouldSetPriorityWhenTaskIsCreated() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        Priority actualPriority = task.getPriority();

        assertEquals(Priority.HIGH, actualPriority);

    }

    @Test
    void shouldSetDueDateWhenTaskIsCreated() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        LocalDate actualDate = task.getDueDate();

        assertEquals(dueDate, actualDate);

    }

    @Test
    void shouldUpdateTitleWhenSetTitleIsCalled() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        task.setTitle("1 Page English Essay");

        assertEquals("1 Page English Essay", task.getTitle());

    }

    @Test
    void shouldUpdatePriorityWhenSetPriorityIsCalled() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        task.setPriority(Priority.LOW);

        assertEquals(Priority.LOW, task.getPriority());

    }

    @Test
    void shouldUpdateStatusWhenSetTaskStatusIsCalled() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        task.setTaskStatus(TaskStatus.IN_PROGRESS);

        assertEquals(TaskStatus.IN_PROGRESS, task.getTaskStatus());

    }

}