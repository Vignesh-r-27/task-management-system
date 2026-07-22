package com.io.tms.dto.task;

import com.io.tms.entity.Priority;
import com.io.tms.entity.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class TaskRequest {

    @NotBlank(message = "title is required")
    private String title;

    private String description;

    @NotNull(message = "Status is required")
    private Status status;

    @NotNull(message = "Priority is required")
    private Priority priority;

    private LocalDate dueDate;
}
