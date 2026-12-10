package com.anthonynguyen.project.controller;

import com.anthonynguyen.project.domain.Priority;
import com.anthonynguyen.project.domain.TaskStatus;
import com.anthonynguyen.project.dto.TaskRequest;
import com.anthonynguyen.project.dto.TaskResponse;
import com.anthonynguyen.project.dto.TaskUpdateRequest;
import com.anthonynguyen.project.exception.TaskNotFoundException;
import com.anthonynguyen.project.security.JwtService;
import com.anthonynguyen.project.service.TaskService;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnTaskWhenTaskExists() throws Exception {

        Long id = 1L;
        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);
        TaskStatus taskStatus = TaskStatus.TO_DO;

        TaskResponse expectedResponse = new TaskResponse(id, title, priority, dueDate, taskStatus );

        when(taskService.getTaskById(id)).thenReturn(expectedResponse);

        mockMvc.perform(get("/api/tasks/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.priority").value(priority.name()))
                .andExpect(jsonPath("$.dueDate").value(dueDate.toString()))
                .andExpect(jsonPath("$.taskStatus").value(taskStatus.name()));

        verify(taskService).getTaskById(id);

    }

    @Test
    void shouldReturnAllTasks() throws Exception {

        Long id = 1L;
        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);
        TaskStatus taskStatus = TaskStatus.TO_DO;

        TaskResponse expectedResponse = new TaskResponse(id, title, priority, dueDate, taskStatus);

        Long id1 = 2L;
        String title1 = "5 Page English Essay";
        Priority priority1 = Priority.HIGH;
        LocalDate dueDate1 = LocalDate.now().plusDays(10);
        TaskStatus taskStatus1 = TaskStatus.TO_DO;

        TaskResponse expectedResponse1 = new TaskResponse(id1, title1, priority1, dueDate1, taskStatus1);

        when(taskService.getAllTasks(null, null, null, null, "ascending")).thenReturn(List.of(expectedResponse, expectedResponse1));

        mockMvc.perform(get("/api/tasks")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[1].id").value(id1))
                .andExpect(jsonPath("$[0].title").value(title))
                .andExpect(jsonPath("$[1].title").value(title1));

        verify(taskService).getAllTasks(null, null, null, null, "ascending");

    }

    @Test
    void shouldCreateTaskAndReturnCreatedResponse() throws Exception {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);

        TaskRequest taskRequest = new TaskRequest();

        taskRequest.setTitle(title);
        taskRequest.setPriority(priority);
        taskRequest.setDueDate(dueDate);

        Long id = 1L;

        TaskResponse expectedResponse = new TaskResponse(id, title, priority, dueDate, TaskStatus.TO_DO);

        when(taskService.createTask(any(TaskRequest.class))).thenReturn(expectedResponse);

        String requestBody = """
        {
            "title": "3 Page English Essay",
            "priority": "HIGH",
            "dueDate": "%s"
        }
        """.formatted(dueDate);

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.priority").value(priority.name()))
                .andExpect(jsonPath("$.dueDate").value(dueDate.toString()))
                .andExpect(jsonPath("$.taskStatus").value(TaskStatus.TO_DO.name()));

        verify(taskService).createTask(any(TaskRequest.class));

    }

    @Test
    void shouldUpdateTaskAndReturnUpdatedResponse() throws Exception {

        Long id = 1L;
        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);
        TaskStatus taskStatus = TaskStatus.TO_DO;

        TaskResponse taskResponse = new TaskResponse(id, title, priority, dueDate, taskStatus);

        TaskUpdateRequest task = new TaskUpdateRequest();
        task.setTitle("3 Page English Essay - Revised");
        task.setTaskStatus(TaskStatus.IN_PROGRESS);

        TaskResponse updatedResponse = new TaskResponse(id, task.getTitle(), priority, dueDate, task.getTaskStatus());

        when(taskService.editTask(eq(id), any(TaskUpdateRequest.class))).thenReturn(updatedResponse);

        String requestBody = """
        {
            "title": "3 Page English Essay - Revised",
            "taskStatus": "IN_PROGRESS"
        }
        """;

        mockMvc.perform(patch("/api/tasks/" + id).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value(updatedResponse.getTitle()))
                .andExpect(jsonPath("$.priority").value(priority.name()))
                .andExpect(jsonPath("$.dueDate").value(dueDate.toString()))
                .andExpect(jsonPath("$.taskStatus").value(TaskStatus.IN_PROGRESS.name()));

        verify(taskService).editTask(eq(id), any(TaskUpdateRequest.class));

    }

    @Test
    void shouldDeleteTaskAndReturnNoContent() throws Exception {

        Long id = 1L;

        mockMvc.perform(delete("/api/tasks/" + id)).andExpect(status().isNoContent());

        verify(taskService).deleteTask(id);

    }

    @Test
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {

        Long id = 1L;
        String message = "Task not found with id: 1";

        when(taskService.getTaskById(id)).thenThrow(new TaskNotFoundException(message));

        mockMvc.perform(get("/api/tasks/" + id)).andExpect(status().isNotFound());

        verify(taskService).getTaskById(id);

    }

    @Test
    void shouldReturnBadRequestWhenTaskRequestIsInvalid() throws Exception {

        LocalDate dueDate = LocalDate.now().plusDays(5);

        String requestBody = """
    {
        "title": "",
        "priority": "HIGH",
        "dueDate": "%s"
    }
    """.formatted(dueDate);

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(requestBody)).andExpect(status().isBadRequest());

    }

}