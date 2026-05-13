package com.lms.ui;

import com.lms.report.ReportService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;

/**
 * ReportsPanel — generate overdue, summary and CSV export reports.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ReportsPanel extends JPanel {

    private final ReportService reportService = new ReportService();
    private JTextArea outputArea;

    public ReportsPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0,0,18,0));
        header.add(UITheme.sectionTitle("Reports & Exports"), BorderLayout.WEST);
        JLabel sub = new JLabel("Generate reports and export data as CSV or text files");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(UITheme.PAPER);

        // Button grid
        JPanel btnGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        btnGrid.setBackground(UITheme.PAPER);

        btnGrid.add(reportCard("📊", "Summary Report",    "Library overview snapshot",              UITheme.SKY,     this::genSummary));
        btnGrid.add(reportCard("⚠",  "Overdue Report",    "All overdue borrowing records",          UITheme.CRIMSON, this::genOverdue));
        btnGrid.add(reportCard("📗", "Export Books CSV",  "Full books catalogue as CSV",            UITheme.EMERALD, this::exportBooks));
        btnGrid.add(reportCard("👥", "Export Members CSV","All member accounts as CSV",             UITheme.GOLD,    this::exportMembers));
        btnGrid.add(reportCard("🔄", "Export Transactions","All transaction history as CSV",        UITheme.INK_2,   this::exportTransactions));
        btnGrid.add(reportCard("🗑", "Clear Output",      "Clear the output log below",            UITheme.INK_3,   this::clearOutput));

        body.add(btnGrid, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setFont(UITheme.FONT_MONO);
        outputArea.setBackground(UITheme.INK);
        outputArea.setForeground(new Color(0xA8, 0xD8, 0xA8));
        outputArea.setEditable(false);
        outputArea.setBorder(new EmptyBorder(14, 16, 14, 16));
        outputArea.setText("  Report output will appear here…\n");
        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.INK, 1));
        scroll.setPreferredSize(new Dimension(0, 200));
        body.add(scroll, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel reportCard(String icon, String title, String desc, Color accent, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,0,3, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.PAPER_3, 1),
                new EmptyBorder(16, 16, 16, 14))));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel ico = new JLabel(icon); ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,22));
        JLabel ttl = new JLabel(title); ttl.setFont(UITheme.FONT_BOLD); ttl.setForeground(UITheme.INK);
        JLabel dsc = new JLabel(desc);  dsc.setFont(UITheme.FONT_SMALL); dsc.setForeground(UITheme.INK_3);
        JButton btn = UITheme.outlineBtn("Generate →");
        btn.setFont(UITheme.FONT_SMALL);
        btn.addActionListener(e -> action.run());

        card.add(ico, BorderLayout.WEST);
        JPanel txt = new JPanel(new BorderLayout(0,3));
        txt.setBackground(Color.WHITE);
        txt.setBorder(new EmptyBorder(0,12,0,0));
        txt.add(ttl, BorderLayout.NORTH);
        txt.add(dsc, BorderLayout.CENTER);
        txt.add(btn, BorderLayout.SOUTH);
        card.add(txt, BorderLayout.CENTER);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(UITheme.PAPER); txt.setBackground(UITheme.PAPER); }
            public void mouseExited(java.awt.event.MouseEvent e)  { card.setBackground(Color.WHITE);   txt.setBackground(Color.WHITE); }
        });
        return card;
    }

    private String chooseSavePath(String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName));
        return fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION
            ? fc.getSelectedFile().getAbsolutePath() : null;
    }

    private void genSummary() {
        String path = chooseSavePath("summary_" + LocalDate.now() + ".txt");
        if (path == null) return;
        log(reportService.generateSummaryReport(path));
    }

    private void genOverdue() {
        String path = chooseSavePath("overdue_" + LocalDate.now() + ".txt");
        if (path == null) return;
        log(reportService.generateOverdueReport(path));
    }

    private void exportBooks() {
        String path = chooseSavePath("books_" + LocalDate.now() + ".csv");
        if (path == null) return;
        log(reportService.exportBooksCSV(path));
    }

    private void exportMembers() {
        String path = chooseSavePath("members_" + LocalDate.now() + ".csv");
        if (path == null) return;
        log(reportService.exportMembersCSV(path));
    }

    private void exportTransactions() {
        String path = chooseSavePath("transactions_" + LocalDate.now() + ".csv");
        if (path == null) return;
        log(reportService.exportTransactionsCSV(path));
    }

    private void clearOutput() { outputArea.setText("  Output cleared.\n"); }

    private void log(String msg) {
        outputArea.append("\n  [" + java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + "]  " + msg + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    public void refresh() {}
}
