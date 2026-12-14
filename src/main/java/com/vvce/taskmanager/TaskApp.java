package com.vvce.taskmanager;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Student Task Manager REST API using only the JDK's built-in HTTP server. */
public class TaskApp {

    private final TaskStore store = new TaskStore();
    private final SlackNotifier slack = SlackNotifier.fromEnv();

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        new TaskApp().start(port);
        System.out.println("Student Task Manager running on port " + port);
    }

    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/health", ex -> send(ex, 200, "{\"status\":\"UP\",\"app\":\"student-task-manager\"}"));
        server.createContext("/tasks", this::handleTasks);
        server.createContext("/", this::serveFrontend);
        server.start();
        return server;
    }

    /** Serves the web page (src/main/resources/static/index.html) at "/". */
    private void serveFrontend(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (!path.equals("/") && !path.equals("/index.html")) {
            send(ex, 404, "{\"error\":\"not found\"}");
            return;
        }
        try (InputStream in = TaskApp.class.getResourceAsStream("/static/index.html")) {
            if (in == null) {
                send(ex, 404, "{\"error\":\"frontend not found\"}");
                return;
            }
            byte[] bytes = in.readAllBytes();
            ex.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private void handleTasks(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String[] parts = ex.getRequestURI().getPath().split("/");   // ["", "tasks", id, "done"]

        try {
            if (parts.length == 2) {                                  // /tasks
                if (method.equals("GET")) {
                    send(ex, 200, toJsonArray(store.findAll()));
                } else if (method.equals("POST")) {
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    String title = Json.field(body, "title");
                    if (title.isBlank()) {
                        send(ex, 400, "{\"error\":\"title is required\"}");
                    } else {
                        Task created = store.create(title, Json.field(body, "subject"));
                        slack.send(":new: New task added: *" + created.getTitle() + "* ("
                                + subjectOf(created.getSubject()) + ")");
                        send(ex, 201, created.toJson());
                    }
                } else {
                    send(ex, 405, "{\"error\":\"method not allowed\"}");
                }
                return;
            }

            long id = Long.parseLong(parts[2]);
            if (parts.length == 3 && method.equals("GET")) {          // /tasks/{id}
                reply(ex, store.findById(id));
            } else if (parts.length == 4 && parts[3].equals("done") && method.equals("PUT")) {
                Optional<Task> done = store.markDone(id);              // /tasks/{id}/done
                done.ifPresent(t -> slack.send(":white_check_mark: Task completed: *" + t.getTitle() + "* ("
                        + subjectOf(t.getSubject()) + ")"));
                reply(ex, done);
            } else if (parts.length == 3 && method.equals("DELETE")) {
                Optional<Task> before = store.findById(id);
                boolean removed = store.delete(id);
                if (removed) before.ifPresent(t -> slack.send(":wastebasket: Task deleted: *" + t.getTitle() + "*"));
                send(ex, removed ? 200 : 404,
                        removed ? "{\"deleted\":true}" : "{\"error\":\"not found\"}");
            } else {
                send(ex, 405, "{\"error\":\"method not allowed\"}");
            }
        } catch (NumberFormatException e) {
            send(ex, 400, "{\"error\":\"invalid id\"}");
        }
    }

    private void reply(HttpExchange ex, Optional<Task> task) throws IOException {
        if (task.isPresent()) {
            send(ex, 200, task.get().toJson());
        } else {
            send(ex, 404, "{\"error\":\"not found\"}");
        }
    }

    private static String subjectOf(String s) {
        return (s == null || s.isBlank()) ? "General" : s;
    }

    static String toJsonArray(List<Task> tasks) {
        return tasks.stream().map(Task::toJson).collect(Collectors.joining(",", "[", "]"));
    }

    private void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
