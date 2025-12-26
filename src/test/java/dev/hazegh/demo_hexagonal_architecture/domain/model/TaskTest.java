package dev.hazegh.demo_hexagonal_architecture.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void shouldCreateNewTaskWithDefaultValues() {
        // Given
        String title = "Test Task";
        String description = "Test Description";

        // When
        Task task = new Task(title, description);

        // Then
        assertNotNull(task.getId());
        assertEquals(title, task.getTitle());
        assertEquals(description, task.getDescription());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());
    }

    @Test
    void shouldMarkTaskAsInProgress() {
        // Given
        Task task = new Task("Test Task", "Description");

        // When
        task.markAsInProgress();

        // Then
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    void shouldMarkTaskAsDone() {
        // Given
        Task task = new Task("Test Task", "Description");

        // When
        task.markAsDone();

        // Then
        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @Test
    void shouldNotAllowMovingCompletedTaskBackToInProgress() {
        // Given
        Task task = new Task("Test Task", "Description");
        task.markAsDone();

        // When & Then
        assertThrows(IllegalStateException.class, task::markAsInProgress);
    }

    @Test
    void shouldUpdateTaskDetails() {
        // Given
        Task task = new Task("Old Title", "Old Description");
        String newTitle = "New Title";
        String newDescription = "New Description";

        // When
        task.updateDetails(newTitle, newDescription);

        // Then
        assertEquals(newTitle, task.getTitle());
        assertEquals(newDescription, task.getDescription());
    }

    @Test
    void shouldNotAllowNullOrEmptyTitle() {
        // Given
        Task task = new Task("Test Task", "Description");

        // When & Then
        assertThrows(IllegalArgumentException.class, 
            () -> task.updateDetails(null, "Description"));
        assertThrows(IllegalArgumentException.class, 
            () -> task.updateDetails("", "Description"));
        assertThrows(IllegalArgumentException.class, 
            () -> task.updateDetails("   ", "Description"));
    }

    @Test
    void shouldChangeStatus() {
        // Given
        Task task = new Task("Test Task", "Description");

        // When
        task.changeStatus(TaskStatus.IN_PROGRESS);

        // Then
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    void shouldNotAllowNullStatus() {
        // Given
        Task task = new Task("Test Task", "Description");

        // When & Then
        assertThrows(IllegalArgumentException.class, 
            () -> task.changeStatus(null));
    }

    @Test
    void shouldNotAllowMovingFromDoneToTodo() {
        // Given
        Task task = new Task("Test Task", "Description");
        task.markAsDone();

        // When & Then
        assertThrows(IllegalStateException.class, 
            () -> task.changeStatus(TaskStatus.TODO));
    }

    @Test
    void shouldAllowMovingFromInProgressToDone() {
        // Given
        Task task = new Task("Test Task", "Description");
        task.markAsInProgress();

        // When
        task.changeStatus(TaskStatus.DONE);

        // Then
        assertEquals(TaskStatus.DONE, task.getStatus());
    }
}

