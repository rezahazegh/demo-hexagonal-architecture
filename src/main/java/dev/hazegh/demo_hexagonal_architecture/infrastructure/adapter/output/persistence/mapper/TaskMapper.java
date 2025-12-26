package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.mapper;

import dev.hazegh.demo_hexagonal_architecture.domain.model.Task;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.entity.TaskJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskJpaEntity toJpaEntity(Task task) {
        if (task == null) {
            return null;
        }
        
        return new TaskJpaEntity(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    public Task toDomain(TaskJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        
        return new Task(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}

