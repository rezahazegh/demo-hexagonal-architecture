package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.hazegh.demo_hexagonal_architecture.domain.model.TaskStatus;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.ChangeStatusRequest;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.CreateTaskRequest;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.UpdateTaskRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateTask() throws Exception {
        // Given
        CreateTaskRequest request = new CreateTaskRequest("Integration Test Task", "Test Description");

        // When & Then
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Integration Test Task"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void shouldRejectCreateTaskWithInvalidData() throws Exception {
        // Given
        CreateTaskRequest request = new CreateTaskRequest("", "Description");

        // When & Then
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.validationErrors").isArray())
                .andExpect(jsonPath("$.validationErrors[0].field").value("title"));
    }

    @Test
    void shouldGetAllTasks() throws Exception {
        // Given - Create a task first
        CreateTaskRequest request = new CreateTaskRequest("Task for GetAll", "Description");
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // When & Then
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));
    }

    @Test
    void shouldGetTaskById() throws Exception {
        // Given - Create a task first
        CreateTaskRequest request = new CreateTaskRequest("Task to Retrieve", "Description");
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String taskId = objectMapper.readTree(responseBody).get("id").asText();

        // When & Then
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Task to Retrieve"));
    }

    @Test
    void shouldReturnNotFoundForNonExistentTask() throws Exception {
        // Given
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        // When & Then
        mockMvc.perform(get("/api/tasks/" + nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(containsString("Task not found")));
    }

    @Test
    void shouldUpdateTask() throws Exception {
        // Given - Create a task first
        CreateTaskRequest createRequest = new CreateTaskRequest("Original Title", "Original Description");
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String taskId = objectMapper.readTree(responseBody).get("id").asText();

        UpdateTaskRequest updateRequest = new UpdateTaskRequest("Updated Title", "Updated Description");

        // When & Then
        mockMvc.perform(put("/api/tasks/" + taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.description").value("Updated Description"));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        // Given - Create a task first
        CreateTaskRequest request = new CreateTaskRequest("Task to Delete", "Description");
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String taskId = objectMapper.readTree(responseBody).get("id").asText();

        // When & Then - Delete
        mockMvc.perform(delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent());

        // Verify deletion
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldChangeTaskStatus() throws Exception {
        // Given - Create a task first
        CreateTaskRequest createRequest = new CreateTaskRequest("Task for Status Change", "Description");
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String taskId = objectMapper.readTree(responseBody).get("id").asText();

        ChangeStatusRequest statusRequest = new ChangeStatusRequest(TaskStatus.IN_PROGRESS);

        // When & Then
        mockMvc.perform(patch("/api/tasks/" + taskId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void shouldNotAllowInvalidStatusTransition() throws Exception {
        // Given - Create a task and mark it as DONE
        CreateTaskRequest createRequest = new CreateTaskRequest("Task for Invalid Transition", "Description");
        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String taskId = objectMapper.readTree(responseBody).get("id").asText();

        // Mark as DONE
        mockMvc.perform(patch("/api/tasks/" + taskId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ChangeStatusRequest(TaskStatus.DONE))));

        // When & Then - Try to move back to TODO (should fail)
        mockMvc.perform(patch("/api/tasks/" + taskId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ChangeStatusRequest(TaskStatus.TODO))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("Cannot move a completed task")));
    }
}

