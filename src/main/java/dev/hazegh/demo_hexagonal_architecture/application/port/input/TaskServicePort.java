package dev.hazegh.demo_hexagonal_architecture.application.port.input;

import dev.hazegh.demo_hexagonal_architecture.domain.model.Task;
import dev.hazegh.demo_hexagonal_architecture.domain.model.TaskStatus;

import java.util.List;
import java.util.UUID;

public interface TaskServicePort {
    Task createTask(String title, String description);
    
    Task updateTask(UUID id, String title, String description);
    
    Task getTask(UUID id);
    
    List<Task> getAllTasks();
    
    void deleteTask(UUID id);
    
    Task changeStatus(UUID id, TaskStatus status);
}

