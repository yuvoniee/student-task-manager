package com.vvce.taskmanager;

/** A single student task, e.g. "Finish DevOps ABA" under subject "DevOps". */
public class Task {
    private final long id;
    private final String title;
    private final String subject;
    private boolean done;

    public Task(long id, String title, String subject) {
        this.id = id;
        this.title = title;
        this.subject = subject;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public boolean isDone() { return done; }
    public void markDone() { this.done = true; }

    /** Converts the task to a JSON string (hand-written to avoid extra libraries). */
    public String toJson() {
        return "{\"id\":" + id
                + ",\"title\":\"" + Json.escape(title) + "\""
                + ",\"subject\":\"" + Json.escape(subject) + "\""
                + ",\"done\":" + done + "}";
    }
}
