package com.lms.util;

import com.lms.util.DatabaseManager;

import java.io.*;
import java.nio.file.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ActivityLogger — logs all system activity to:
 *   1. The activity_log database table
 *   2. A rotating daily log file in /logs/
 *
 * Usage:
 *   ActivityLogger.log("INFO", "BORROW", "Book borrowed", "admin");
 *   ActivityLogger.info("LOGIN", "Admin logged in", "admin");
 *   ActivityLogger.error("DB", "Connection failed", "system");
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ActivityLogger {

    private static final Logger LOG  = Logger.getLogger(ActivityLogger.class.getName());
    private static final String LOGS_DIR = "logs";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DT_FMT   = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        // Create logs directory on startup
        try { Files.createDirectories(Paths.get(LOGS_DIR)); }
        catch (IOException e) { LOG.warning("Could not create logs directory: " + e.getMessage()); }
    }

    private ActivityLogger() {}

    // ── Public convenience methods ────────────────────────────
    public static void info(String category, String action, String performedBy) {
        log("INFO", category, action, performedBy, null);
    }

    public static void info(String category, String action, String performedBy, String details) {
        log("INFO", category, action, performedBy, details);
    }

    public static void success(String category, String action, String performedBy) {
        log("SUCCESS", category, action, performedBy, null);
    }

    public static void success(String category, String action, String performedBy, String details) {
        log("SUCCESS", category, action, performedBy, details);
    }

    public static void warning(String category, String action, String performedBy, String details) {
        log("WARNING", category, action, performedBy, details);
    }

    public static void error(String category, String action, String performedBy, String details) {
        log("ERROR", category, action, performedBy, details);
    }

    // ── Core log method ───────────────────────────────────────
    public static void log(String level, String category, String action,
                           String performedBy, String details) {
        LocalDateTime now = LocalDateTime.now();

        // 1. Write to file
        writeToFile(level, category, action, performedBy, details, now);

        // 2. Write to database (non-blocking — fail silently)
        writeToDB(level, category, action, performedBy, details);
    }

    // ── File logging ─────────────────────────────────────────
    private static void writeToFile(String level, String category, String action,
                                     String performedBy, String details, LocalDateTime now) {
        String fileName = LOGS_DIR + File.separator + "lms_" + now.format(DATE_FMT) + ".log";
        String line = String.format("[%s] [%-7s] [%-15s] %-40s | User: %-20s | %s%n",
            now.format(DT_FMT),
            level,
            category,
            action,
            performedBy,
            details != null ? details : "");

        try (FileWriter fw = new FileWriter(fileName, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(line);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Failed to write to log file", e);
        }
    }

    // ── DB logging ────────────────────────────────────────────
    private static void writeToDB(String level, String category, String action,
                                   String performedBy, String details) {
        String sql = "INSERT INTO activity_log(log_level,category,action,performed_by,details) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, level);
            ps.setString(2, category);
            ps.setString(3, action);
            ps.setString(4, performedBy);
            ps.setString(5, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Silent fail — don't crash the app if logging fails
        }
    }

    // ── Read log file for display ─────────────────────────────
    public static String readTodaysLog() {
        String fileName = LOGS_DIR + File.separator + "lms_" + LocalDate.now().format(DATE_FMT) + ".log";
        try {
            return new String(Files.readAllBytes(Paths.get(fileName)));
        } catch (IOException e) {
            return "No log entries for today yet.";
        }
    }

    public static String readLogForDate(LocalDate date) {
        String fileName = LOGS_DIR + File.separator + "lms_" + date.format(DATE_FMT) + ".log";
        try {
            return new String(Files.readAllBytes(Paths.get(fileName)));
        } catch (IOException e) {
            return "No log file found for " + date.format(DATE_FMT);
        }
    }

    public static String[] getAvailableLogFiles() {
        File dir = new File(LOGS_DIR);
        String[] files = dir.list((d, name) -> name.startsWith("lms_") && name.endsWith(".log"));
        return files != null ? files : new String[0];
    }
}
