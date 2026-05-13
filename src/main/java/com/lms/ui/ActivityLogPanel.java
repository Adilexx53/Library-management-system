package com.lms.ui;

import com.lms.util.ActivityLogger;
import com.lms.util.DatabaseManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ActivityLogPanel — admin view of all system activity logs.
 * Shows both DB logs and provides file log viewer.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ActivityLogPanel extends JPanel {

    private JTable            table;
    private DefaultTableModel tableModel;
    private JComboBox<String> levelFilter;
    private JComboBox<String> categoryFilter;
    private JTextArea         fileLogArea;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");
    private static final String[] COLS = {"Log ID","Time","Level","Category","Action","Performed By","Details"};

    public ActivityLogPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("Activity Log"), BorderLayout.WEST);
        JLabel sub = new JLabel("Complete audit trail of all system activities");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Tabbed view: DB log vs File log
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("📊  Database Log", buildDBLogPanel());
        tabs.addTab("📄  Log Files",     buildFileLogPanel());
        add(tabs, BorderLayout.CENTER);
    }

    // ── Database log tab ─────────────────────────────────────
    private JPanel buildDBLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PAPER);
        panel.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0, 0, 10, 0));

        levelFilter = new JComboBox<>(new String[]{"All Levels","INFO","SUCCESS","WARNING","ERROR"});
        levelFilter.setFont(UITheme.FONT_BODY); levelFilter.setPreferredSize(new Dimension(130, 34));

        categoryFilter = new JComboBox<>(new String[]{"All Categories","LOGIN","LOGOUT","BORROW",
            "RETURN","BOOK_ADDED","BOOK_UPDATED","MEMBER_REGISTERED","TICKET","RESERVATION",
            "PASSWORD_RESET","DB"});
        categoryFilter.setFont(UITheme.FONT_BODY); categoryFilter.setPreferredSize(new Dimension(160, 34));

        JButton applyBtn = UITheme.primaryBtn("Apply");
        JButton refreshBtn = UITheme.outlineBtn("↻ Refresh");
        JButton clearBtn = UITheme.dangerBtn("Clear Log");

        applyBtn.addActionListener(e -> loadDBLog());
        refreshBtn.addActionListener(e -> loadDBLog());
        clearBtn.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                "Clear ALL activity log entries? This cannot be undone.",
                "Confirm Clear", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                try (Statement st = DatabaseManager.getInstance().getConnection().createStatement()) {
                    st.execute("DELETE FROM activity_log");
                    loadDBLog();
                    JOptionPane.showMessageDialog(this, "Activity log cleared.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Failed: " + ex.getMessage());
                }
            }
        });

        toolbar.add(new JLabel("Level:")); toolbar.add(levelFilter);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(new JLabel("Category:")); toolbar.add(categoryFilter);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(applyBtn); toolbar.add(refreshBtn);
        toolbar.add(Box.createHorizontalStrut(16)); toolbar.add(clearBtn);

        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(2).setMaxWidth(80);
        table.getColumnModel().getColumn(3).setMaxWidth(130);
        table.getColumnModel().getColumn(5).setMaxWidth(140);

        // Level badge renderer
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v==null?"":v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                switch(v==null?"":v.toString()) {
                    case "INFO"    -> { l.setBackground(UITheme.SKY_LT);      l.setForeground(UITheme.SKY); }
                    case "SUCCESS" -> { l.setBackground(UITheme.EMERALD_LT);  l.setForeground(UITheme.EMERALD); }
                    case "WARNING" -> { l.setBackground(new Color(0xFEF3E2)); l.setForeground(UITheme.ORANGE); }
                    case "ERROR"   -> { l.setBackground(UITheme.CRIMSON_LT);  l.setForeground(UITheme.CRIMSON); }
                    default        -> { l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── File log tab ─────────────────────────────────────────
    private JPanel buildFileLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PAPER);
        panel.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0, 0, 10, 0));

        JComboBox<String> fileBox = new JComboBox<>();
        fileBox.setFont(UITheme.FONT_BODY);
        fileBox.setPreferredSize(new Dimension(200, 34));

        // Populate with available log files
        String[] files = ActivityLogger.getAvailableLogFiles();
        for (String f : files) fileBox.addItem(f);
        if (fileBox.getItemCount() == 0) fileBox.addItem("(No log files yet)");

        JButton loadBtn = UITheme.primaryBtn("Load");
        JButton todayBtn = UITheme.outlineBtn("Today's Log");

        fileLogArea = new JTextArea();
        fileLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        fileLogArea.setBackground(UITheme.INK);
        fileLogArea.setForeground(new Color(0xA8, 0xD8, 0xA8));
        fileLogArea.setEditable(false);
        fileLogArea.setText("  Select a log file above and click Load.\n");

        loadBtn.addActionListener(e -> {
            String selected = (String) fileBox.getSelectedItem();
            if (selected != null && !selected.startsWith("(")) {
                // Extract date from filename lms_YYYY-MM-DD.log
                try {
                    String datePart = selected.replace("lms_","").replace(".log","");
                    LocalDate date = LocalDate.parse(datePart);
                    fileLogArea.setText(ActivityLogger.readLogForDate(date));
                    fileLogArea.setCaretPosition(0);
                } catch (Exception ex) {
                    fileLogArea.setText("Could not load file: " + ex.getMessage());
                }
            }
        });

        todayBtn.addActionListener(e -> {
            fileLogArea.setText(ActivityLogger.readTodaysLog());
            fileLogArea.setCaretPosition(0);
        });

        toolbar.add(new JLabel("Log File:")); toolbar.add(fileBox);
        toolbar.add(loadBtn); toolbar.add(todayBtn);

        JScrollPane scroll = new JScrollPane(fileLogArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.INK, 1));

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Load logs from DB ─────────────────────────────────────
    private void loadDBLog() {
        tableModel.setRowCount(0);
        String level    = (String) levelFilter.getSelectedItem();
        String category = (String) categoryFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder(
            "SELECT * FROM activity_log WHERE 1=1 ");
        if (!"All Levels".equals(level))      sql.append("AND log_level='").append(level).append("' ");
        if (!"All Categories".equals(category)) sql.append("AND category='").append(category).append("' ");
        sql.append("ORDER BY log_time DESC LIMIT 500");

        try (Statement st = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("log_time");
                tableModel.addRow(new Object[]{
                    rs.getInt("log_id"),
                    ts != null ? ts.toLocalDateTime().format(FMT) : "",
                    rs.getString("log_level"),
                    rs.getString("category"),
                    rs.getString("action"),
                    rs.getString("performed_by"),
                    rs.getString("details") != null ? rs.getString("details") : ""
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load logs: " + e.getMessage());
        }
    }

    public void refresh() { loadDBLog(); }
}
