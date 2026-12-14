package com.vvce.taskmanager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlackNotifierTest {

    @Test
    void disabledWithoutWebhookUrl() {
        assertFalse(new SlackNotifier(null).isEnabled());
        assertFalse(new SlackNotifier("").isEnabled());
        assertFalse(new SlackNotifier("http://insecure.example").isEnabled());
    }

    @Test
    void enabledWithHttpsUrl() {
        assertTrue(new SlackNotifier("https://hooks.slack.com/services/T/B/X").isEnabled());
    }

    @Test
    void sendNeverThrowsWhenDisabled() {
        assertDoesNotThrow(() -> new SlackNotifier("").send("hello"));
    }
}
