package com.vvce.taskmanager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTest {

    @Test
    void readsFieldFromJson() {
        String body = "{\"title\":\"Submit ABA\",\"subject\":\"DevOps\"}";
        assertEquals("Submit ABA", Json.field(body, "title"));
        assertEquals("DevOps", Json.field(body, "subject"));
    }

    @Test
    void missingFieldGivesEmptyString() {
        assertEquals("", Json.field("{}", "title"));
    }

    @Test
    void taskSerialisesToJson() {
        Task t = new Task(1, "Learn \"Docker\"", "DevOps");
        assertEquals("{\"id\":1,\"title\":\"Learn \\\"Docker\\\"\",\"subject\":\"DevOps\",\"done\":false}", t.toJson());
    }
}
