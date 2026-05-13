package com.lms.ui;

import com.lms.security.SessionManager;
import com.lms.service.AuthService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MainFrame — application shell with top navbar + sidebar + content area.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class MainFrame extends JFrame {

    private static final int NAV_W = 220;
    private static final int NAV_H = 58;

    private JPanel          contentArea;
    private CardLayout      cardLayout;
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private String          currentPage = "";

    private final Map<String, JButton> navBtns = new LinkedHashMap<>();

    // Pages
    private DashboardPanel    dashboardPanel;
    private BooksPanel        booksPanel;
    private MembersPanel      membersPanel;
    private BorrowReturnPanel borrowReturnPanel;
    private RecordsPanel      recordsPanel;
    private ReportsPanel      reportsPanel;
    private TicketsPanel      ticketsPanel;
    private ReservationsPanel reservationsPanel;
    private ActivityLogPanel  activityLogPanel;

    public MainFrame() {
        super("Library Management System");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { confirmExit(); }
        });
        buildUI();
        setMinimumSize(new Dimension(1100, 700));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        navigate("dashboard");
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAPER);
        setContentPane(root);

        root.add(buildTopNav(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.add(buildSidebar(), BorderLayout.WEST);

        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.PAPER);
        body.add(contentArea, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        // Initialise all panels
        dashboardPanel    = new DashboardPanel(this);
        booksPanel        = new BooksPanel();
        membersPanel      = new MembersPanel();
        borrowReturnPanel = new BorrowReturnPanel();
        recordsPanel      = new RecordsPanel();
        reportsPanel      = new ReportsPanel();
        ticketsPanel      = new TicketsPanel();
        reservationsPanel = new ReservationsPanel();
        activityLogPanel  = new ActivityLogPanel();

        addPage("dashboard",    dashboardPanel);
        addPage("books",        booksPanel);
        addPage("members",      membersPanel);
        addPage("borrow",       borrowReturnPanel);
        addPage("records",      recordsPanel);
        addPage("reports",      reportsPanel);
        addPage("tickets",      ticketsPanel);
        addPage("reservations", reservationsPanel);
        addPage("activitylog",  activityLogPanel);
    }

    private void addPage(String key, JPanel panel) {
        pages.put(key, panel);
        contentArea.add(panel, key);
    }

    // ── Top Navigation Bar ────────────────────────────────────
    private JPanel buildTopNav() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UITheme.INK);
        nav.setPreferredSize(new Dimension(0, NAV_H));
        nav.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x2A, 0x3A, 0x4A)));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setBackground(UITheme.INK);
        brand.setPreferredSize(new Dimension(NAV_W, NAV_H));
        brand.setBorder(new EmptyBorder(0, 16, 0, 0));
        JLabel brandIcon = new JLabel("📚");
        brandIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel brandName = new JLabel("<html><b style='color:#F7F4EE'>LibraryMS</b><br>" +
            "<span style='color:#5D6D7E;font-size:9px'>Management System</span></html>");
        brandName.setFont(UITheme.FONT_BODY);
        brand.add(brandIcon); brand.add(brandName);
        nav.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        right.setBackground(UITheme.INK);
        SessionManager sm = SessionManager.getInstance();
        JLabel userLabel = new JLabel(sm.getDisplayName() + "  |  " + sm.getRoleLabel());
        userLabel.setFont(UITheme.FONT_SMALL);
        userLabel.setForeground(new Color(0xA0, 0xB8, 0xCC));
        right.add(userLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(UITheme.FONT_SMALL);
        logoutBtn.setForeground(new Color(0xA0, 0xB8, 0xCC));
        logoutBtn.setBackground(UITheme.INK);
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3A, 0x4A, 0x5A), 1, true),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> doLogout());
        right.add(logoutBtn);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }

    // ── Sidebar ───────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.INK);
        sidebar.setPreferredSize(new Dimension(NAV_W, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x22, 0x32, 0x42)));

        sidebar.add(Box.createVerticalStrut(16));
        addNavSection(sidebar, "MAIN");
        addNavItem(sidebar, "⊞", "dashboard",    "Dashboard");
        addNavItem(sidebar, "📗", "books",        "Books Catalogue");
        addNavItem(sidebar, "👥", "members",      "Members");

        sidebar.add(Box.createVerticalStrut(10));
        addNavSection(sidebar, "TRANSACTIONS");
        addNavItem(sidebar, "🔄", "borrow",       "Borrow / Return");
        addNavItem(sidebar, "📋", "records",      "Records");

        sidebar.add(Box.createVerticalStrut(10));
        addNavSection(sidebar, "SUPPORT");
        addNavItem(sidebar, "🎫", "tickets",      "Support Tickets");
        addNavItem(sidebar, "📚", "reservations", "Reservations");

        if (SessionManager.getInstance().isLibrarian()) {
            sidebar.add(Box.createVerticalStrut(10));
            addNavSection(sidebar, "SYSTEM");
            addNavItem(sidebar, "📊", "reports",     "Reports");
            addNavItem(sidebar, "📋", "activitylog", "Activity Log");
        }

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private void addNavSection(JPanel sidebar, String label) {
        JLabel lbl = new JLabel("  " + label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(0x3A, 0x4E, 0x60));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(4, 16, 4, 0));
        sidebar.add(lbl);
    }

    private void addNavItem(JPanel sidebar, String icon, String key, String label) {
        JButton btn = new JButton("  " + icon + "   " + label);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(new Color(0x7A, 0x90, 0xA4));
        btn.setBackground(UITheme.INK);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        btn.addActionListener(e -> navigate(key));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!key.equals(currentPage)) {
                    btn.setBackground(new Color(0x18, 0x28, 0x38));
                    btn.setForeground(UITheme.PAPER);
                }
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!key.equals(currentPage)) {
                    btn.setBackground(UITheme.INK);
                    btn.setForeground(new Color(0x7A, 0x90, 0xA4));
                }
            }
        });

        navBtns.put(key, btn);
        sidebar.add(btn);
    }

    // ── Navigation ────────────────────────────────────────────
    public void navigate(String page) {
        currentPage = page;
        cardLayout.show(contentArea, page);

        navBtns.forEach((key, btn) -> {
            boolean active = key.equals(page);
            btn.setBackground(active ? new Color(0x1E, 0x30, 0x44) : UITheme.INK);
            btn.setForeground(active ? UITheme.PAPER : new Color(0x7A, 0x90, 0xA4));
            btn.setBorder(active
                ? BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.GOLD)
                : BorderFactory.createEmptyBorder(0, 3, 0, 0));
        });

        switch (page) {
            case "dashboard"    -> dashboardPanel.refresh();
            case "books"        -> booksPanel.refresh();
            case "members"      -> membersPanel.refresh();
            case "borrow"       -> borrowReturnPanel.refresh();
            case "records"      -> recordsPanel.refresh();
            case "reports"      -> reportsPanel.refresh();
            case "tickets"      -> ticketsPanel.refresh();
            case "reservations" -> reservationsPanel.refresh();
            case "activitylog"  -> activityLogPanel.refresh();
        }
    }

    // ── Logout ────────────────────────────────────────────────
    private void doLogout() {
        int r = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Logout",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            new AuthService().logout();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void confirmExit() {
        int r = JOptionPane.showConfirmDialog(this,
            "Exit the Library Management System?", "Confirm Exit",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            com.lms.util.DatabaseManager.getInstance().shutdown();
            System.exit(0);
        }
    }
}
