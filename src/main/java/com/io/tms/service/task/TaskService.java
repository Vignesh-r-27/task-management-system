package com.io.tms.service.task;

import com.io.tms.dto.task.TaskRequest;
import com.io.tms.dto.task.TaskResponse;

import java.util.List;

public interface TaskService {
    TaskResponse createTask(TaskRequest taskRequest);
    List<TaskResponse> getAllTasks();
    TaskResponse getTaskById(Long id);
    TaskResponse updateTaskById(Long id, TaskRequest taskRequest);
    void deleteTaskById(Long id);
}
