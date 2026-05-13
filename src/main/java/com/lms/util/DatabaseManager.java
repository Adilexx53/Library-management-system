package com.lms.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DatabaseManager — JDBC connection utility.
 * Reads credentials from db.properties (classpath).
 * Provides a singleton Connection for the desktop app.
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class DatabaseManager {

    private static final Logger LOG = Logger.getLogger(DatabaseManager.class.getName());
    private static DatabaseManager instance;
    private Connection connection;

    // ── config keys ──────────────────────────────────────────
    private static final String PROP_FILE = "db.properties";
    private String url;
    private String user;
    private String password;

    // ── private constructor ───────────────────────────────────
    private DatabaseManager() {
        loadProperties();
        connect();
    }

    /** Returns the singleton instance. */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // ── load db.properties ────────────────────────────────────
    private void loadProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(PROP_FILE)) {
            if (in == null) {
                // Fallback defaults — change these to match your MySQL setup
                url      = "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
                user     = "root";
                password = "";
                LOG.warning("db.properties not found — using defaults");
                return;
            }
            props.load(in);
            url      = props.getProperty("db.url");
            user     = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Failed to load database properties", e);
        }
    }

    // ── establish connection ──────────────────────────────────
    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, user, password);
            LOG.info("Database connected successfully.");
        } catch (ClassNotFoundException e) {
            LOG.log(Level.SEVERE, "MySQL JDBC Driver not found. Add mysql-connector-j to classpath.", e);
            throw new RuntimeException("JDBC Driver missing", e);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to connect to database: " + e.getMessage(), e);
            throw new RuntimeException("DB connection failed", e);
        }
    }

    /**
     * Returns a live Connection, reconnecting if stale.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(3)) {
                LOG.info("Connection lost — reconnecting…");
                connect();
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Connection check failed — reconnecting", e);
            connect();
        }
        return connection;
    }

    /** Convenience: begin a transaction. */
    public void beginTransaction() throws SQLException {
        getConnection().setAutoCommit(false);
    }

    /** Commit current transaction. */
    public void commit() throws SQLException {
        getConnection().commit();
        getConnection().setAutoCommit(true);
    }

    /** Rollback current transaction. */
    public void rollback() {
        try {
            getConnection().rollback();
            getConnection().setAutoCommit(true);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Rollback failed", e);
        }
    }

    /** Safely close a ResultSet. */
    public static void close(ResultSet rs) {
        if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
    }

    /** Safely close a Statement. */
    public static void close(Statement st) {
        if (st != null) try { st.close(); } catch (SQLException ignored) {}
    }

    /** Close the singleton connection (call on app exit). */
    public void shutdown() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOG.info("Database connection closed.");
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error closing connection", e);
        }
    }
}
