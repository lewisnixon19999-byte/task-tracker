package com.tasktracker.task;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

// Maps web requests to the service. Everything returned is sent back as JSON.
@RestController
@RequestMapping("/tasks")
public class TaskController
{
    private final TaskService taskService;

    public TaskController(TaskService taskService)
    {
        this.taskService = taskService;
    }

    // GET /tasks, or GET /tasks?done=true to filter
    @GetMapping
    public List<Task> getTasks(@RequestParam(required = false) Boolean done)
    {
        if (done == null)
        {
            return taskService.getAllTasks();
        }
        return taskService.getTasksByDone(done);
    }

    @GetMapping("/overdue")
    public List<Task> getOverdueTasks()
    {
        return taskService.getOverdueTasks();
    }

    @GetMapping("/{id}")
    public Task getTask(@PathVariable Long id)
    {
        return taskService.getTask(id);
    }

    // @Valid checks the rules in TaskRequest (e.g. title not blank) before we get here
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task createTask(@Valid @RequestBody TaskRequest request)
    {
        return taskService.createTask(request);
    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request)
    {
        return taskService.updateTask(id, request);
    }

    @PatchMapping("/{id}/done")
    public Task markDone(@PathVariable Long id)
    {
        return taskService.markDone(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id)
    {
        taskService.deleteTask(id);
    }
}
