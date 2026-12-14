package com.app.backend.util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Demonstrates IO: writes log entries to a rotating daily log file using Java's
 * BufferedWriter / FileWriter (java.io), and falls back to System.err on failure.
 *
 * Also demonstrates INHERITANCE-ready design: a subclass could override write()
 * to route log lines to a database or remote endpoint instead.
 */
public class ApplicationLogger {

    private static final String LOG_DIR = "logs";
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_DATE  = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final String context;

    public ApplicationLogger(Class<?> clazz) {
        this.context = clazz.getSimpleName();
        ensureLogDirectory();
    }

    public void info(String message) {
        write("INFO ", message, null);
    }

    public void warn(String message) {
        write("WARN ", message, null);
    }

    public void error(String message, Throwable cause) {
        write("ERROR", message, cause);
    }

    public void debug(String message) {
        write("DEBUG", message, null);
    }

    private void ensureLogDirectory() {
        try {
            Path dir = Paths.get(LOG_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (IOException ex) {
            System.err.println("[ApplicationLogger] Cannot create log directory: " + ex.getMessage());
        }
    }

    protected void write(String level, String message, Throwable cause) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP);
        String date      = LocalDateTime.now().format(FILE_DATE);
        String logFile   = LOG_DIR + "/academy-" + date + ".log";
        String line      = "[" + timestamp + "] [" + level + "] [" + context + "] " + message;

        // Also print to console so Spring Boot log remains visible
        System.out.println(line);

        // Write to file using Java IO
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFile, true))) {
            bw.write(line);
            bw.newLine();
            if (cause != null) {
                bw.write("  Caused by: " + cause.getClass().getName() + ": " + cause.getMessage());
                bw.newLine();
            }
        } catch (IOException ex) {
            System.err.println("[ApplicationLogger] Failed to write log: " + ex.getMessage());
        }
    }
}
