package com.tasktracker.task;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring writes the SQL for these from the method names, e.g. findByDone -> WHERE done = ?
public interface TaskRepository extends JpaRepository<Task, Long>
{
    List<Task> findByDone(boolean done);

    List<Task> findByDoneFalseAndDueDateBefore(LocalDate date);
}
