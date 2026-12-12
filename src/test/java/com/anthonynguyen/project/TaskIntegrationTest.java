package com.anthonynguyen.project;

import com.anthonynguyen.project.domain.Priority;
import com.anthonynguyen.project.domain.Task;
import com.anthonynguyen.project.domain.User;
import com.anthonynguyen.project.dto.TaskRequest;
import com.anthonynguyen.project.dto.TaskResponse;
import com.anthonynguyen.project.dto.TaskUpdateRequest;
import com.anthonynguyen.project.repository.TaskRepository;
import com.anthonynguyen.project.repository.UserRepository;
import com.anthonynguyen.project.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    private String createAuthToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getId());
    }

    @Test
    void shouldCreateTaskAndPersistIt() throws Exception {

        String email = "test02123522026@example.com";
        String password = "password";

        User user = new User(email, password);
        User savedUser = userRepository.save(user);

        String token = createAuthToken(savedUser);

        assertTrue(jwtService.isTokenValid(token.substring(7)));

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);

        TaskRequest taskRequest = new TaskRequest();
        taskRequest.setTitle(title);
        taskRequest.setPriority(priority);
        taskRequest.setDueDate(dueDate);

        String requestBody = objectMapper.writeValueAsString(taskRequest);

        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andReturn();

        assertEquals(HttpStatus.CREATED.value(), result.getResponse().getStatus());

        List<Task> savedTasks = taskRepository.findByUser_Id(savedUser.getId());

        assertEquals(1, savedTasks.size());
        assertEquals(title, savedTasks.get(0).getTitle());
    }

    @Test
    void shouldRetrieveTaskAndReturnIt() throws Exception {

        String email = "test0212422026@example.com";
        String password = "password";

        User user = new User(email, password);
        User savedUser = userRepository.save(user);

        String token = createAuthToken(savedUser);

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);

        Task task = new Task(title, priority, dueDate);
        task.setUser(savedUser);

        Task savedTask = taskRepository.save(task);

        MvcResult result = mockMvc.perform(get("/api/tasks/" + savedTask.getId())
                        .header("Authorization", token))
                .andReturn();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());

        TaskResponse taskResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                TaskResponse.class
        );

        assertEquals(title, taskResponse.getTitle());
        assertEquals(priority, taskResponse.getPriority());
    }

    @Test
    void shouldUpdateAndDeleteTask() throws Exception {

        String email = "test0212222026@example.com";
        String password = "password";

        User user = new User(email, password);
        User savedUser = userRepository.save(user);

        String token = createAuthToken(savedUser);

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.now().plusDays(5);

        Task task = new Task(title, priority, dueDate);
        task.setUser(savedUser);

        Task savedTask = taskRepository.save(task);

        TaskUpdateRequest taskUpdateRequest = new TaskUpdateRequest();
        taskUpdateRequest.setTitle("4 Page Essay");
        taskUpdateRequest.setPriority(Priority.LOW);
        taskUpdateRequest.setDueDate(LocalDate.now().plusDays(10));

        String requestBody = objectMapper.writeValueAsString(taskUpdateRequest);

        MvcResult result = mockMvc.perform(patch("/api/tasks/" + savedTask.getId())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andReturn();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());

        Task updatedTask = taskRepository.findById(savedTask.getId()).orElseThrow();

        assertEquals(taskUpdateRequest.getTitle(), updatedTask.getTitle());
        assertEquals(taskUpdateRequest.getPriority(), updatedTask.getPriority());
        assertEquals(taskUpdateRequest.getDueDate(), updatedTask.getDueDate());

        MvcResult deleteResult = mockMvc.perform(delete("/api/tasks/" + savedTask.getId())
                        .header("Authorization", token))
                .andReturn();

        assertEquals(HttpStatus.NO_CONTENT.value(), deleteResult.getResponse().getStatus());
        assertFalse(taskRepository.existsById(savedTask.getId()));
    }
}
