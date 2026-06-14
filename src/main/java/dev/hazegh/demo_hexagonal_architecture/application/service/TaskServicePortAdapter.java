package dev.hazegh.demo_hexagonal_architecture.application.service;

import dev.hazegh.demo_hexagonal_architecture.application.port.input.TaskServicePort;
import dev.hazegh.demo_hexagonal_architecture.domain.exception.InvalidTaskStateException;
import dev.hazegh.demo_hexagonal_architecture.domain.exception.TaskNotFoundException;
import dev.hazegh.demo_hexagonal_architecture.domain.model.Task;
import dev.hazegh.demo_hexagonal_architecture.domain.model.TaskStatus;
import dev.hazegh.demo_hexagonal_architecture.domain.port.output.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TaskServicePortAdapter implements TaskServicePort {

    private final TaskRepository taskRepository;

    public TaskServicePortAdapter(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task createTask(String title, String description) {
        Task task = new Task(title, description);
        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(UUID id, String title, String description) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        
        try {
            task.updateDetails(title, description);
            return taskRepository.save(task);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new InvalidTaskStateException("Failed to update task: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Task getTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public void deleteTask(UUID id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    @Override
    public Task changeStatus(UUID id, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        
        try {
            task.changeStatus(status);
            return taskRepository.save(task);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new InvalidTaskStateException("Failed to change status: " + e.getMessage(), e);
        }
    }
}

