package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence;

import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.output.persistence.entity.TaskJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TaskJpaRepository extends JpaRepository<TaskJpaEntity, UUID> {
}

