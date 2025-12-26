package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence;

import dev.hazegh.demo_hexagonal_architecture.domain.model.Task;
import dev.hazegh.demo_hexagonal_architecture.domain.model.TaskStatus;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.entity.TaskJpaEntity;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.mapper.TaskMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@Import({TaskRepositoryAdapter.class, TaskMapper.class})
class TaskRepositoryAdapterTest {

    @Autowired
    private TaskRepositoryAdapter taskRepositoryAdapter;

    @Test
    void shouldSaveTask() {
        // Given
        Task task = new Task("Test Task", "Test Description");

        // When
        Task savedTask = taskRepositoryAdapter.save(task);

        // Then
        assertNotNull(savedTask);
        assertNotNull(savedTask.getId());
        assertEquals("Test Task", savedTask.getTitle());
        assertEquals("Test Description", savedTask.getDescription());
        assertEquals(TaskStatus.TODO, savedTask.getStatus());
    }

    @Test
    void shouldFindTaskById() {
        // Given
        Task task = new Task("Test Task", "Test Description");
        Task savedTask = taskRepositoryAdapter.save(task);

        // When
        Optional<Task> foundTask = taskRepositoryAdapter.findById(savedTask.getId());

        // Then
        assertTrue(foundTask.isPresent());
        assertEquals(savedTask.getId(), foundTask.get().getId());
        assertEquals("Test Task", foundTask.get().getTitle());
    }

    @Test
    void shouldReturnEmptyWhenTaskNotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();

        // When
        Optional<Task> foundTask = taskRepositoryAdapter.findById(nonExistentId);

        // Then
        assertFalse(foundTask.isPresent());
    }

    @Test
    void shouldFindAllTasks() {
        // Given
        Task task1 = new Task("Task 1", "Description 1");
        Task task2 = new Task("Task 2", "Description 2");
        taskRepositoryAdapter.save(task1);
        taskRepositoryAdapter.save(task2);

        // When
        List<Task> tasks = taskRepositoryAdapter.findAll();

        // Then
        assertNotNull(tasks);
        assertTrue(tasks.size() >= 2);
    }

    @Test
    void shouldDeleteTaskById() {
        // Given
        Task task = new Task("Task to Delete", "Description");
        Task savedTask = taskRepositoryAdapter.save(task);
        UUID taskId = savedTask.getId();

        // When
        taskRepositoryAdapter.deleteById(taskId);

        // Then
        Optional<Task> foundTask = taskRepositoryAdapter.findById(taskId);
        assertFalse(foundTask.isPresent());
    }

    @Test
    void shouldCheckIfTaskExists() {
        // Given
        Task task = new Task("Test Task", "Description");
        Task savedTask = taskRepositoryAdapter.save(task);

        // When
        boolean exists = taskRepositoryAdapter.existsById(savedTask.getId());
        boolean notExists = taskRepositoryAdapter.existsById(UUID.randomUUID());

        // Then
        assertTrue(exists);
        assertFalse(notExists);
    }

    @Test
    void shouldUpdateTask() {
        // Given
        Task task = new Task("Original Title", "Original Description");
        Task savedTask = taskRepositoryAdapter.save(task);
        
        // When
        savedTask.updateDetails("Updated Title", "Updated Description");
        Task updatedTask = taskRepositoryAdapter.save(savedTask);

        // Then
        assertEquals("Updated Title", updatedTask.getTitle());
        assertEquals("Updated Description", updatedTask.getDescription());
    }
}

