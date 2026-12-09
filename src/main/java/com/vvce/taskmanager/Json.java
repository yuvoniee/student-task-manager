package com.vvce.taskmanager;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tiny JSON helpers so the project needs no external dependency. */
public final class Json {
    private Json() { }

    public static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /** Reads a string field such as "title" from a flat JSON object; returns "" if absent. */
    public static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : "";
    }
}
