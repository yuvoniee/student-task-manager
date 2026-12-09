package com.vvce.taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/** Keeps tasks in memory, so the project needs no database. */
public class TaskStore {

    private final Map<Long, Task> tasks = new ConcurrentSkipListMap<>();
    private final AtomicLong counter = new AtomicLong();

    public Task create(String title, String subject) {
        Task task = new Task(counter.incrementAndGet(), title, subject);
        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Optional<Task> markDone(long id) {
        Optional<Task> task = findById(id);
        task.ifPresent(Task::markDone);
        return task;
    }

    public boolean delete(long id) {
        return tasks.remove(id) != null;
    }
}
