package com.tasktracker.task;

public class TaskNotFoundException extends RuntimeException
{
    public TaskNotFoundException(Long id)
    {
        super("No task with id " + id);
    }
}
