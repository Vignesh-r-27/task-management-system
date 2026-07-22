package com.io.tms.service.task.impl;

import com.io.tms.dto.task.TaskRequest;
import com.io.tms.dto.task.TaskResponse;
import com.io.tms.entity.Task;
import com.io.tms.entity.User;
import com.io.tms.exception.TaskNotFoundException;
import com.io.tms.repositroy.TaskRepository;
import com.io.tms.repositroy.UserRepository;
import com.io.tms.service.task.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // Entity -> Response DTO
    private TaskResponse mapToResponse(Task task) {
        TaskResponse response = new TaskResponse();

        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        return response;
    }

    // Request DTO -> Entity
    private Task mapToEntity(TaskRequest request) {
        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        return task;
    }

    // Update existing entity
    private void updateEntity(Task task, TaskRequest request) {
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
    }

    // Find task by id and logged-in user
    private Task findTaskById(Long id) {

        // Get logged-in user's email
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName();

        // Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Find only this user's task
        return taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new TaskNotFoundException("Task not found with id: " + id));
    }

    @Override
    public TaskResponse createTask(TaskRequest taskRequest) {

        // Get logged-in user's email from JWT
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName();

        // Find the user in database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create Task
        Task task = mapToEntity(taskRequest);

        // Assign task to logged-in user
        task.setUser(user);

        // Save Task
        Task savedTask = taskRepository.save(task);

        return mapToResponse(savedTask);
    }

    @Override
    public List<TaskResponse> getAllTasks() {

        // Get logged-in user's email
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName();

        // Find logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Return only this user's tasks
        return taskRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public TaskResponse getTaskById(Long id) {

        Task task = findTaskById(id);

        return mapToResponse(task);
    }

    @Override
    public TaskResponse updateTaskById(Long id, TaskRequest taskRequest) {

        Task task = findTaskById(id);

        updateEntity(task, taskRequest);

        Task savedTask = taskRepository.save(task);

        return mapToResponse(savedTask);
    }

    @Override
    public void deleteTaskById(Long id) {

        Task task = findTaskById(id);

        taskRepository.delete(task);
    }
}