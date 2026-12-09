package com.vvce.taskmanager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskStoreTest {

    @Test
    void createAssignsIdAndStoresTask() {
        TaskStore store = new TaskStore();
        Task saved = store.create("Write DevOps report", "DevOps");
        assertEquals(1, saved.getId());
        assertEquals(1, store.findAll().size());
    }

    @Test
    void markDoneUpdatesTask() {
        TaskStore store = new TaskStore();
        Task saved = store.create("Revise Docker", "DevOps");
        assertTrue(store.markDone(saved.getId()).orElseThrow().isDone());
    }

    @Test
    void deleteRemovesTask() {
        TaskStore store = new TaskStore();
        Task saved = store.create("Old task", "MEE");
        assertTrue(store.delete(saved.getId()));
        assertTrue(store.findById(saved.getId()).isEmpty());
    }

    @Test
    void deletingMissingTaskReturnsFalse() {
        assertFalse(new TaskStore().delete(99));
    }
}
