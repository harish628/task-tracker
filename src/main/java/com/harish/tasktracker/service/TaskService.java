package com.harish.tasktracker.service;

import com.harish.tasktracker.exception.ResourceNotFoundException;
import com.harish.tasktracker.model.Task;
import com.harish.tasktracker.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    @Autowired
    public TaskService(TaskRepository taskRepository, NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public Task updateTask(Long id, Task updated) {
        Task existing = getTaskById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());

        boolean justCompleted = updated.getStatus() == Task.TaskStatus.DONE
                && existing.getStatus() != Task.TaskStatus.DONE;

        existing.setStatus(updated.getStatus());
        Task saved = taskRepository.save(existing);

        if (justCompleted) {
            notificationService.notifyTaskCompleted(saved);
        }
        return saved;
    }

    public void deleteTask(Long id) {
        Task existing = getTaskById(id);
        taskRepository.delete(existing);
    }
}
