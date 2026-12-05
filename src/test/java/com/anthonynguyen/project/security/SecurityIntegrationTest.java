package com.anthonynguyen.project.security;

import com.anthonynguyen.project.domain.Priority;
import com.anthonynguyen.project.domain.Task;
import com.anthonynguyen.project.domain.User;
import com.anthonynguyen.project.repository.TaskRepository;
import com.anthonynguyen.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private JwtService jwtService;

    private String createAuthToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getId());
    }

    @Test
    void shouldReturnUnauthorizedWhenNoTokenIsProvided() throws Exception {

        ResultActions result = mockMvc.perform(get("/api/tasks/1"));

        result.andExpect(status().isUnauthorized());

    }

    @Test
    void shouldAllowAuthenticatedRequestWithValidToken() throws Exception {

        String email = "test021222202900996@234example.com";
        String password = "password";

        User user = new User(email, password);
        User savedUser = userRepository.save(user);

        String token = createAuthToken(savedUser);

        ResultActions result = mockMvc.perform(get("/api/tasks").header("Authorization", token));

        result.andExpect(status().isOk());

    }

    @Test
    void shouldReturnUnauthorizedWhenInvalidTokenIsProvided() throws Exception {

        String token = "Bearer invalid-token";

        ResultActions result = mockMvc.perform(get("/api/tasks").header("Authorization", token));

        result.andExpect(status().isUnauthorized());

    }

    @Test
    void shouldReturnNotFoundWhenUserAccessesAnotherUsersTask () throws Exception {

        String email = "test021222202900996@234example.com";
        String password = "password";

        User userA = new User(email, password);
        User savedUserA = userRepository.save(userA);

        String email1 = "test02122322202900996@234example.com";
        String password1 = "password";

        User userB = new User(email1, password1);
        User savedUserB = userRepository.save(userB);

        String title = "3 Page English Essay";
        Priority priority = Priority.HIGH;
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task taskA = new Task(title, priority, dueDate);
        taskA.setUser(savedUserA);

        String tokenB = createAuthToken(savedUserB);

        Task savedTaskA = taskRepository.save(taskA);

        ResultActions result = mockMvc.perform(get("/api/tasks/" + savedTaskA.getId()).header("Authorization", tokenB));

        result.andExpect(status().isNotFound());

    }






}
