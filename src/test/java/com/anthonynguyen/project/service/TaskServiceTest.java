package com.anthonynguyen.project.service;

import com.anthonynguyen.project.domain.Priority;
import com.anthonynguyen.project.domain.Task;
import com.anthonynguyen.project.domain.User;
import com.anthonynguyen.project.dto.TaskRequest;
import com.anthonynguyen.project.dto.TaskResponse;
import com.anthonynguyen.project.dto.TaskUpdateRequest;
import com.anthonynguyen.project.exception.TaskNotFoundException;
import com.anthonynguyen.project.repository.TaskRepository;
import com.anthonynguyen.project.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @BeforeEach
    void setUp() {

        Authentication authentication = new UsernamePasswordAuthenticationToken("1", null);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getAllTasks() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        when(taskRepository.findByUser_Id(1L)).thenReturn(List.of(task));

        List<TaskResponse> response = taskService.getAllTasks(null, null, false, null, null);

        assertEquals(1, response.size());

        assertEquals(title, response.get(0).getTitle());

    }

    @Test
    void getTaskById() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        when(taskRepository.findByIdAndUser_Id(1L, 1L)).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTaskById(1L);

        assertEquals(title, response.getTitle());

        assertEquals(priority, response.getPriority());

        assertEquals(dueDate, response.getDueDate());

    }

    @Test
    void createTask() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        String email = "test@example.com";
        String password = "password";

        User user = new User(email, password);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        TaskRequest taskRequest = new TaskRequest();
        taskRequest.setTitle(title);
        taskRequest.setPriority(priority);
        taskRequest.setDueDate(dueDate);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.createTask(taskRequest);

        assertEquals(title, response.getTitle());
        assertEquals(priority, response.getPriority());
        assertEquals(dueDate, response.getDueDate());

        verify(taskRepository).save(any(Task.class));

    }

    @Test
    void editTask() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        when(taskRepository.findByIdAndUser_Id(1L, 1L)).thenReturn(Optional.of(task));

        TaskUpdateRequest taskUpdateRequest = new TaskUpdateRequest();
        taskUpdateRequest.setTitle("4 Page Essay");
        taskUpdateRequest.setPriority(Priority.LOW);
        taskUpdateRequest.setDueDate(LocalDate.of(2027, 1, 15));

        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse response = taskService.editTask(1L, taskUpdateRequest);

        assertEquals("4 Page Essay", response.getTitle());
        assertEquals(Priority.LOW, response.getPriority());
        assertEquals(LocalDate.of(2027, 1, 15), response.getDueDate());

        verify(taskRepository).save(any(Task.class));

    }

    @Test
    void deleteTask() {

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = new Task(title, priority, dueDate);

        when(taskRepository.findByIdAndUser_Id(1L, 1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);

    }

    @Test
    void shouldThrowExceptionWhenTaskDoesNotExist() {

        when(taskRepository.findByIdAndUser_Id(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> {

            taskService.getTaskById(1L);

        });

    }

    @Test
    void shouldThrowExceptionWhenEditingNonexistentTask() {

        when(taskRepository.findByIdAndUser_Id(1L, 1L)).thenReturn(Optional.empty());

        TaskUpdateRequest taskUpdateRequest = new TaskUpdateRequest();

        assertThrows(TaskNotFoundException.class, () -> {

            taskService.editTask(1L, taskUpdateRequest);

        });

    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentTask() {
        when(taskRepository.findByIdAndUser_Id(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> {

            taskService.deleteTask(1L);

        });

    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
}