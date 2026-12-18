package com.tasktracker.task;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// What a client sends when creating or updating a task. Kept separate from Task
// so clients can't set things like the id or createdAt themselves.
public record TaskRequest(
    @NotBlank(message = "title is required")
    @Size(max = 100, message = "title must be 100 characters or fewer")
    String title,

    @Size(max = 500, message = "description must be 500 characters or fewer")
    String description,

    LocalDate dueDate,

    // Only used when updating. Left out (null) means "don't change it"
    Boolean done
)
{
}
