package com.vvce.taskmanager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Posts short messages to a Slack Incoming Webhook.
 * Enabled only when the SLACK_WEBHOOK_URL environment variable is set,
 * so local runs and unit tests never touch the network.
 */
public class SlackNotifier {

    private final String webhookUrl;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();

    public SlackNotifier(String webhookUrl) {
        this.webhookUrl = webhookUrl == null ? "" : webhookUrl.trim();
    }

    public static SlackNotifier fromEnv() {
        return new SlackNotifier(System.getenv("SLACK_WEBHOOK_URL"));
    }

    public boolean isEnabled() {
        return webhookUrl.startsWith("https://");
    }

    /** Fire-and-forget: never blocks or breaks an API request if Slack is down. */
    public void send(String text) {
        if (!isEnabled()) return;
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(webhookUrl))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"text\":\"" + Json.escape(text) + "\"}"))
                    .build();
            client.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                    .exceptionally(e -> null);
        } catch (RuntimeException e) {
            // ignore: notifications are best-effort
        }
    }
}
