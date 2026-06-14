package dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest;

import dev.hazegh.demo_hexagonal_architecture.application.port.input.TaskServicePort;
import dev.hazegh.demo_hexagonal_architecture.domain.model.Task;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.ChangeStatusRequest;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.CreateTaskRequest;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.TaskResponse;
import dev.hazegh.demo_hexagonal_architecture.infrastructure.adapter.input.rest.dto.UpdateTaskRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskServicePort taskServicePort;

    public TaskController(TaskServicePort taskServicePort) {
        this.taskServicePort = taskServicePort;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task task = taskServicePort.createTask(request.getTitle(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponse.fromDomain(task));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        List<TaskResponse> tasks = taskServicePort.getAllTasks().stream()
                .map(TaskResponse::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable UUID id) {
        Task task = taskServicePort.getTask(id);
        return ResponseEntity.ok(TaskResponse.fromDomain(task));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskRequest request) {
        Task task = taskServicePort.updateTask(id, request.getTitle(), request.getDescription());
        return ResponseEntity.ok(TaskResponse.fromDomain(task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {
        taskServicePort.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ChangeStatusRequest request) {
        Task task = taskServicePort.changeStatus(id, request.getStatus());
        return ResponseEntity.ok(TaskResponse.fromDomain(task));
    }
}

