package com.lms.ui;

import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Transaction;
import com.lms.security.SessionManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DashboardPanel — live stats cards + activity feed + quick actions.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class DashboardPanel extends JPanel {

    private final MainFrame       mainFrame;
    private final BookDAO         bookDAO   = new BookDAO();
    private final MemberDAO       memberDAO = new MemberDAO();
    private final TransactionDAO  txnDAO    = new TransactionDAO();

    // Stat card value labels (updated on refresh)
    private JLabel statBooks, statMembers, statBorrowed, statOverdue;

    // Activity list
    private JPanel activityPanel;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        // ── Page header ──────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = UITheme.sectionTitle("Dashboard");
        String name = SessionManager.getInstance().getDisplayName();
        JLabel sub   = new JLabel("Welcome, " + name + "  —  Library overview at a glance");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.INK_3);
        header.add(title, BorderLayout.NORTH);
        header.add(sub,   BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // ── Body: vertical stack ─────────────────────────────
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.PAPER);

        body.add(buildStatsRow());
        body.add(Box.createVerticalStrut(20));

        // Lower two-column layout
        JPanel lower = new JPanel(new GridLayout(1, 2, 20, 0));
        lower.setBackground(UITheme.PAPER);
        lower.add(buildActivityCard());
        lower.add(buildRightColumn());
        body.add(lower);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.PAPER);
        add(scroll, BorderLayout.CENTER);
    }

    // ── Stats row ─────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setBackground(UITheme.PAPER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        statBooks    = new JLabel("—"); statBooks.setFont(new Font("Serif",Font.BOLD,30)); statBooks.setForeground(UITheme.INK);
        statMembers  = new JLabel("—"); statMembers.setFont(new Font("Serif",Font.BOLD,30)); statMembers.setForeground(UITheme.INK);
        statBorrowed = new JLabel("—"); statBorrowed.setFont(new Font("Serif",Font.BOLD,30)); statBorrowed.setForeground(UITheme.INK);
        statOverdue  = new JLabel("—"); statOverdue.setFont(new Font("Serif",Font.BOLD,30)); statOverdue.setForeground(UITheme.INK);

        row.add(statCard("Total Books",    statBooks,    UITheme.SKY));
        row.add(statCard("Members",        statMembers,  UITheme.EMERALD));
        row.add(statCard("Books Borrowed", statBorrowed, UITheme.GOLD));
        row.add(statCard("Overdue",        statOverdue,  UITheme.CRIMSON));
        return row;
    }

    private JPanel statCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.PAPER_3, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18))));
        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.INK_3);
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ── Activity card ─────────────────────────────────────────
    private JPanel buildActivityCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(Color.WHITE);
        cardHeader.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("Recent Activity");
        title.setFont(UITheme.FONT_H3);
        title.setForeground(UITheme.INK);
        JButton viewAll = UITheme.outlineBtn("View All");
        viewAll.setFont(UITheme.FONT_SMALL);
        viewAll.addActionListener(e -> mainFrame.navigate("records"));
        cardHeader.add(title,   BorderLayout.WEST);
        cardHeader.add(viewAll, BorderLayout.EAST);
        cardHeader.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,UITheme.PAPER_2),
            new EmptyBorder(14,18,14,18)));
        card.add(cardHeader, BorderLayout.NORTH);

        activityPanel = new JPanel();
        activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
        activityPanel.setBackground(Color.WHITE);
        activityPanel.setBorder(new EmptyBorder(6, 18, 10, 18));
        card.add(new JScrollPane(activityPanel) {{
            setBorder(null); getViewport().setBackground(Color.WHITE);
        }}, BorderLayout.CENTER);
        return card;
    }

    // ── Right column: quick actions + overdue alert ───────────
    private JPanel buildRightColumn() {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(UITheme.PAPER);

        col.add(buildQuickActions());
        col.add(Box.createVerticalStrut(16));
        col.add(buildOverdueAlert());
        return col;
    }

    private JPanel buildQuickActions() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        JLabel title = new JLabel("Quick Actions");
        title.setFont(UITheme.FONT_H3);
        title.setForeground(UITheme.INK);
        title.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,UITheme.PAPER_2),
            new EmptyBorder(14,18,14,18)));
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setBackground(Color.WHITE);
        grid.setBorder(new EmptyBorder(14, 14, 14, 14));

        grid.add(qaBtn("📗", "Add Book",   () -> mainFrame.navigate("books")));
        grid.add(qaBtn("👤", "Add Member", () -> mainFrame.navigate("members")));
        grid.add(qaBtn("📤", "Borrow",     () -> mainFrame.navigate("borrow")));
        grid.add(qaBtn("📥", "Return",     () -> mainFrame.navigate("borrow")));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel qaBtn(String icon, String label, Runnable action) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(UITheme.PAPER);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PAPER_3, 1),
            new EmptyBorder(12, 8, 12, 8)));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel ico = new JLabel(icon, SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.INK_2);
        p.add(ico, BorderLayout.CENTER);
        p.add(lbl, BorderLayout.SOUTH);
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { action.run(); }
            public void mouseEntered(java.awt.event.MouseEvent e) { p.setBackground(Color.WHITE); }
            public void mouseExited(java.awt.event.MouseEvent e)  { p.setBackground(UITheme.PAPER); }
        });
        return p;
    }

    private JPanel buildOverdueAlert() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.CRIMSON_LT);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.CRIMSON),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xF0, 0xB8, 0xBF), 1),
                new EmptyBorder(14, 16, 14, 16))));

        JLabel title = new JLabel("⚠  Overdue Items");
        title.setFont(UITheme.FONT_H3);
        title.setForeground(UITheme.CRIMSON);
        card.add(title, BorderLayout.NORTH);

        JTextArea area = new JTextArea("Loading…");
        area.setFont(UITheme.FONT_SMALL);
        area.setForeground(UITheme.INK_2);
        area.setBackground(UITheme.CRIMSON_LT);
        area.setEditable(false);
        area.setBorder(new EmptyBorder(8, 0, 8, 0));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        card.add(area, BorderLayout.CENTER);
        card.putClientProperty("overdueArea", area);

        JButton sendBtn = UITheme.dangerBtn("Send Reminders");
        sendBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Reminder notifications sent to all overdue members.", "Reminders Sent",
            JOptionPane.INFORMATION_MESSAGE));
        card.add(sendBtn, BorderLayout.SOUTH);
        return card;
    }

    // ── Refresh ───────────────────────────────────────────────
    public void refresh() {
        txnDAO.markOverdues();

        statBooks.setText   (String.valueOf(bookDAO.countTotal()));
        statMembers.setText (String.valueOf(memberDAO.countTotal()));
        statBorrowed.setText(String.valueOf(txnDAO.countActiveBorrowsTotal()));
        statOverdue.setText (String.valueOf(txnDAO.countOverdue()));

        // Activity feed
        activityPanel.removeAll();
        List<Transaction> recent = txnDAO.findAll();
        int limit = Math.min(recent.size(), 8);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM");
        for (int i = 0; i < limit; i++) {
            Transaction t = recent.get(i);
            boolean isReturn = "Returned".equals(t.getStatus());
            boolean isOver   = "Overdue".equals(t.getStatus());
            Color dot = isReturn ? UITheme.EMERALD : isOver ? UITheme.CRIMSON : UITheme.SKY;
            String action = isReturn ? "returned" : isOver ? "OVERDUE —" : "borrowed";
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(Color.WHITE);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            row.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.PAPER_2));

            JPanel dotP = new JPanel();
            dotP.setPreferredSize(new Dimension(10,10));
            dotP.setBackground(Color.WHITE);
            JLabel dotL = new JLabel("●");
            dotL.setForeground(dot);
            dotL.setFont(UITheme.FONT_SMALL);
            dotP.add(dotL);

            JLabel text = new JLabel("<html><b>" + esc(t.getMemberName()) + "</b> " + action +
                " <i>" + esc(t.getBookTitle()) + "</i></html>");
            text.setFont(UITheme.FONT_SMALL);
            text.setForeground(UITheme.INK_2);

            String dateStr = t.getBorrowDate() != null ? t.getBorrowDate().format(fmt) : "";
            JLabel dateL = new JLabel(dateStr);
            dateL.setFont(UITheme.FONT_SMALL);
            dateL.setForeground(UITheme.INK_3);

            row.add(dotP,  BorderLayout.WEST);
            row.add(text,  BorderLayout.CENTER);
            row.add(dateL, BorderLayout.EAST);
            activityPanel.add(row);
        }
        if (limit == 0) {
            JLabel empty = new JLabel("No transactions yet.");
            empty.setFont(UITheme.FONT_SMALL);
            empty.setForeground(UITheme.INK_3);
            activityPanel.add(empty);
        }
        activityPanel.revalidate();
        activityPanel.repaint();

        // Overdue alert text (walk card tree to find it)
        updateOverdueAlert();
        revalidate(); repaint();
    }

    private void updateOverdueAlert() {
        List<Transaction> all = txnDAO.findActive();
        java.time.LocalDate today = java.time.LocalDate.now();
        StringBuilder sb = new StringBuilder();
        int cnt = 0;
        for (Transaction t : all) {
            if (t.getDueDate() != null && today.isAfter(t.getDueDate()) && t.getReturnDate() == null) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(t.getDueDate(), today);
                sb.append(t.getMemberName()).append(" — ").append(t.getBookTitle())
                  .append("  (").append(days).append("d)\n");
                cnt++;
            }
        }
        // Find the JTextArea in the overdue alert card
        findOverdueArea(this, cnt == 0 ? "No overdue items at this time." : sb.toString().trim());
    }

    private void findOverdueArea(Container c, String text) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JTextArea ta) { ta.setText(text); return; }
            if (comp instanceof Container ct) findOverdueArea(ct, text);
        }
    }

    private String esc(String s) { return s == null ? "" : s.replace("<","&lt;"); }
}
