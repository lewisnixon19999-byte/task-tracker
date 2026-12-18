package com.tasktracker.task;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

// The rules for working with tasks. The controller handles HTTP, this handles the logic.
@Service
public class TaskService
{
    private final TaskRepository taskRepository;

    // Spring passes the repository in for us (constructor injection)
    public TaskService(TaskRepository taskRepository)
    {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks()
    {
        return taskRepository.findAll();
    }

    public List<Task> getTasksByDone(boolean done)
    {
        return taskRepository.findByDone(done);
    }

    public List<Task> getOverdueTasks()
    {
        return taskRepository.findByDoneFalseAndDueDateBefore(LocalDate.now());
    }

    public Task getTask(Long id)
    {
        return taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task createTask(TaskRequest request)
    {
        Task task = new Task(request.title(), request.description(), request.dueDate());
        return taskRepository.save(task);
    }

    public Task updateTask(Long id, TaskRequest request)
    {
        Task task = getTask(id);

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());

        if (request.done() != null)
        {
            task.setDone(request.done());
        }

        return taskRepository.save(task);
    }

    public Task markDone(Long id)
    {
        Task task = getTask(id);
        task.setDone(true);
        return taskRepository.save(task);
    }

    public void deleteTask(Long id)
    {
        // Check first so deleting a missing task gives a 404 rather than silently doing nothing
        if (!taskRepository.existsById(id))
        {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }
}
