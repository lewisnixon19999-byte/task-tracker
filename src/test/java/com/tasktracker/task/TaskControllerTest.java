package com.tasktracker.task;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Only starts the web layer. MockMvc sends fake HTTP requests, and the service is a mock.
@WebMvcTest(TaskController.class)
class TaskControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getTasksReturnsJsonList() throws Exception
    {
        when(taskService.getAllTasks()).thenReturn(List.of(new Task("Buy milk", null, null)));

        mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Buy milk"))
            .andExpect(jsonPath("$[0].done").value(false));
    }

    @Test
    void getTasksCanFilterByDone() throws Exception
    {
        when(taskService.getTasksByDone(true)).thenReturn(List.of());

        mockMvc.perform(get("/tasks").param("done", "true"))
            .andExpect(status().isOk());

        verify(taskService).getTasksByDone(true);
    }

    @Test
    void createReturns201() throws Exception
    {
        when(taskService.createTask(any(TaskRequest.class))).thenReturn(new Task("Buy milk", null, null));

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Buy milk\", \"dueDate\": \"2026-01-10\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Buy milk"));
    }

    @Test
    void createWithBlankTitleReturns400() throws Exception
    {
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"  \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("title is required"));

        // The request should be rejected before it reaches the service
        verify(taskService, never()).createTask(any(TaskRequest.class));
    }

    @Test
    void createWithBadDateReturns400() throws Exception
    {
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Buy milk\", \"dueDate\": \"next tuesday\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void missingTaskReturns404() throws Exception
    {
        when(taskService.getTask(42L)).thenThrow(new TaskNotFoundException(42L));

        mockMvc.perform(get("/tasks/42"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("No task with id 42"));
    }

    @Test
    void deleteReturns204() throws Exception
    {
        mockMvc.perform(delete("/tasks/1"))
            .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1L);
    }

    @Test
    void deleteMissingTaskReturns404() throws Exception
    {
        doThrow(new TaskNotFoundException(7L)).when(taskService).deleteTask(7L);

        mockMvc.perform(delete("/tasks/7"))
            .andExpect(status().isNotFound());
    }
}
