package com.vvce.taskmanager;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskAppTest {

    private static HttpServer server;
    private static String base;
    private static final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void startServer() throws Exception {
        server = new TaskApp().start(0);              // port 0 = any free port
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    private HttpResponse<String> call(String method, String path, String body) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + path));
        b.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return client.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void homePageIsServed() throws Exception {
        HttpResponse<String> r = call("GET", "/", null);
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("Student Task Manager"));
    }

    @Test
    void unknownPathReturns404() throws Exception {
        assertEquals(404, call("GET", "/nothing-here", null).statusCode());
    }

    @Test
    void healthReturnsUp() throws Exception {
        HttpResponse<String> r = call("GET", "/health", null);
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("UP"));
    }

    @Test
    void createThenFetchTask() throws Exception {
        HttpResponse<String> created = call("POST", "/tasks", "{\"title\":\"Submit ABA\",\"subject\":\"DevOps\"}");
        assertEquals(201, created.statusCode());
        assertTrue(call("GET", "/tasks", null).body().contains("Submit ABA"));
    }

    @Test
    void missingTitleIsRejected() throws Exception {
        assertEquals(400, call("POST", "/tasks", "{}").statusCode());
    }

    @Test
    void unknownTaskReturns404() throws Exception {
        assertEquals(404, call("GET", "/tasks/9999", null).statusCode());
    }
}
