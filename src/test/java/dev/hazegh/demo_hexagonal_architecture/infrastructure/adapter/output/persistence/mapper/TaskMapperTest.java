package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.mapper;

import dev.hazegh.demo_hexagonal_architecture.domain.model.Task;
import dev.hazegh.demo_hexagonal_architecture.domain.model.TaskStatus;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.entity.TaskJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TaskMapperTest {

    private TaskMapper taskMapper;

    @BeforeEach
    void setUp() {
        taskMapper = new TaskMapper();
    }

    @Test
    void shouldMapDomainTaskToJpaEntity() {
        // Given
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        Task task = new Task(id, "Test Task", "Test Description", 
                           TaskStatus.TODO, now, now);

        // When
        TaskJpaEntity entity = taskMapper.toJpaEntity(task);

        // Then
        assertNotNull(entity);
        assertEquals(task.getId(), entity.getId());
        assertEquals(task.getTitle(), entity.getTitle());
        assertEquals(task.getDescription(), entity.getDescription());
        assertEquals(task.getStatus(), entity.getStatus());
        assertEquals(task.getCreatedAt(), entity.getCreatedAt());
        assertEquals(task.getUpdatedAt(), entity.getUpdatedAt());
    }

    @Test
    void shouldMapJpaEntityToDomainTask() {
        // Given
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        TaskJpaEntity entity = new TaskJpaEntity(id, "Test Task", "Test Description",
                                                 TaskStatus.IN_PROGRESS, now, now);

        // When
        Task task = taskMapper.toDomain(entity);

        // Then
        assertNotNull(task);
        assertEquals(entity.getId(), task.getId());
        assertEquals(entity.getTitle(), task.getTitle());
        assertEquals(entity.getDescription(), task.getDescription());
        assertEquals(entity.getStatus(), task.getStatus());
        assertEquals(entity.getCreatedAt(), task.getCreatedAt());
        assertEquals(entity.getUpdatedAt(), task.getUpdatedAt());
    }

    @Test
    void shouldReturnNullWhenMappingNullTask() {
        // When
        TaskJpaEntity entity = taskMapper.toJpaEntity(null);

        // Then
        assertNull(entity);
    }

    @Test
    void shouldReturnNullWhenMappingNullEntity() {
        // When
        Task task = taskMapper.toDomain(null);

        // Then
        assertNull(task);
    }

    @Test
    void shouldPreserveAllFieldsInBidirectionalMapping() {
        // Given
        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();
        Task originalTask = new Task(id, "Original Task", "Original Description",
                                     TaskStatus.DONE, createdAt, updatedAt);

        // When
        TaskJpaEntity entity = taskMapper.toJpaEntity(originalTask);
        Task mappedTask = taskMapper.toDomain(entity);

        // Then
        assertEquals(originalTask.getId(), mappedTask.getId());
        assertEquals(originalTask.getTitle(), mappedTask.getTitle());
        assertEquals(originalTask.getDescription(), mappedTask.getDescription());
        assertEquals(originalTask.getStatus(), mappedTask.getStatus());
        assertEquals(originalTask.getCreatedAt(), mappedTask.getCreatedAt());
        assertEquals(originalTask.getUpdatedAt(), mappedTask.getUpdatedAt());
    }
}

