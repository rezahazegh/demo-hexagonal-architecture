package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto;

import dev.hazegh.demo_hexagonal_architecture.domain.model.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeStatusRequest {
    
    @NotNull(message = "Status is required")
    private TaskStatus status;
}

