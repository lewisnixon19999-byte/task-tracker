package com.tasktracker.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Plain unit tests: the repository is a mock, so no database or Spring is involved
@ExtendWith(MockitoExtension.class)
class TaskServiceTest
{
    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskStartsNotDone()
    {
        // Hand back whatever task the service tries to save
        when(taskRepository.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));

        TaskRequest request = new TaskRequest("Buy milk", "Semi-skimmed", LocalDate.of(2026, 1, 10), null);
        Task created = taskService.createTask(request);

        assertThat(created.getTitle()).isEqualTo("Buy milk");
        assertThat(created.getDueDate()).isEqualTo(LocalDate.of(2026, 1, 10));
        assertThat(created.isDone()).isFalse();
    }

    @Test
    void getTaskThrowsWhenMissing()
    {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(99L))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessage("No task with id 99");
    }

    @Test
    void updateLeavesDoneAloneWhenNotGiven()
    {
        Task existing = new Task("Old title", null, null);
        existing.setDone(true);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));

        Task updated = taskService.updateTask(1L, new TaskRequest("New title", null, null, null));

        assertThat(updated.getTitle()).isEqualTo("New title");
        assertThat(updated.isDone()).isTrue();
    }

    @Test
    void markDoneSetsDone()
    {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(new Task("Walk dog", null, null)));
        when(taskRepository.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));

        Task task = taskService.markDone(1L);

        assertThat(task.isDone()).isTrue();
    }

    @Test
    void deleteMissingTaskThrowsAndDeletesNothing()
    {
        when(taskRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(5L))
            .isInstanceOf(TaskNotFoundException.class);
        verify(taskRepository, never()).deleteById(5L);
    }

    @Test
    void overdueUsesTodaysDate()
    {
        taskService.getOverdueTasks();

        verify(taskRepository).findByDoneFalseAndDueDateBefore(LocalDate.now());
    }
}
