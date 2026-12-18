package com.tasktracker.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

// Only starts the database layer, and rolls back after each test
@DataJpaTest
class TaskRepositoryTest
{
    @Autowired
    private TaskRepository taskRepository;

    @Test
    void savingSetsIdAndCreatedAt()
    {
        Task saved = taskRepository.save(new Task("Write README", null, null));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.isDone()).isFalse();
    }

    @Test
    void findByDoneOnlyReturnsMatchingTasks()
    {
        Task finished = new Task("Finished task", null, null);
        finished.setDone(true);
        taskRepository.save(finished);
        taskRepository.save(new Task("Open task", null, null));

        List<Task> doneTasks = taskRepository.findByDone(true);

        assertThat(doneTasks).hasSize(1);
        assertThat(doneTasks.get(0).getTitle()).isEqualTo("Finished task");
    }

    @Test
    void overdueSkipsFinishedAndFutureTasks()
    {
        LocalDate today = LocalDate.of(2026, 6, 15);

        taskRepository.save(new Task("Late", null, today.minusDays(3)));
        taskRepository.save(new Task("Not due yet", null, today.plusDays(3)));
        taskRepository.save(new Task("No due date", null, null));

        Task lateButDone = new Task("Late but done", null, today.minusDays(1));
        lateButDone.setDone(true);
        taskRepository.save(lateButDone);

        List<Task> overdue = taskRepository.findByDoneFalseAndDueDateBefore(today);

        assertThat(overdue).hasSize(1);
        assertThat(overdue.get(0).getTitle()).isEqualTo("Late");
    }
}
