package com.lms.ui;

import com.lms.dao.TransactionDAO;
import com.lms.model.Member;
import com.lms.model.Transaction;
import com.lms.security.SessionManager;
import com.lms.service.AuthService;
import com.lms.service.BookService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * MemberFrame — restricted portal for logged-in library members.
 * Includes: Browse Books, My Borrowed Books, My Profile,
 *           Submit Support Ticket, Reserve a Book.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class MemberFrame extends JFrame {

    private final BookService    bookService = new BookService();
    private final TransactionDAO txnDAO      = new TransactionDAO();

    private JPanel     contentArea;
    private CardLayout cardLayout;

    // Nav buttons
    private JButton btnBrowse, btnMyBooks, btnProfile, btnTickets, btnReserve;

    // Panels
    private JPanel browsePanel;
    private JPanel myBooksPanel;
    private JPanel profilePanel;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public MemberFrame() {
        super("Library Management System — Member Portal");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { confirmExit(); }
        });
        buildUI();
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        navigate("browse");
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

        browsePanel  = buildBrowsePanel();
        myBooksPanel = buildMyBooksPanel();
        profilePanel = buildProfilePanel();

        contentArea.add(browsePanel,  "browse");
        contentArea.add(myBooksPanel, "mybooks");
        contentArea.add(profilePanel, "profile");

        body.add(contentArea, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
    }

    // ── Top Nav ───────────────────────────────────────────────
    private JPanel buildTopNav() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UITheme.INK);
        nav.setPreferredSize(new Dimension(0, 58));
        nav.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x2A, 0x3A, 0x4A)));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setBackground(UITheme.INK);
        brand.setBorder(new EmptyBorder(0, 16, 0, 0));
        JLabel ico  = new JLabel("📚");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel name = new JLabel("<html><b style='color:#F7F4EE'>LibraryMS</b><br>" +
            "<span style='color:#5D6D7E;font-size:9px'>Member Portal</span></html>");
        brand.add(ico); brand.add(name);
        nav.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        right.setBackground(UITheme.INK);
        Member m = SessionManager.getInstance().getCurrentMember();
        JLabel userLabel = new JLabel(m.getFullName() + "  |  " + m.getMemberCode() + "  |  " + m.getMemberType());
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
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x22, 0x32, 0x42)));

        sidebar.add(Box.createVerticalStrut(16));
        addNavLabel(sidebar, "LIBRARY");

        btnBrowse  = navBtn("📗", "Browse Books");
        btnMyBooks = navBtn("📋", "My Borrowed Books");
        btnProfile = navBtn("👤", "My Profile");

        btnBrowse.addActionListener(e  -> navigate("browse"));
        btnMyBooks.addActionListener(e -> navigate("mybooks"));
        btnProfile.addActionListener(e -> navigate("profile"));

        sidebar.add(btnBrowse);
        sidebar.add(btnMyBooks);
        sidebar.add(btnProfile);

        sidebar.add(Box.createVerticalStrut(10));
        addNavLabel(sidebar, "ACTIONS");

        // Reserve a Book — opens dialog directly
        btnReserve = navBtn("📚", "Reserve a Book");
        btnReserve.addActionListener(e -> new ReserveBookDialog(this).setVisible(true));
        sidebar.add(btnReserve);

        // Support Tickets — opens dialog directly
        btnTickets = navBtn("🎫", "Support Ticket");
        btnTickets.addActionListener(e -> new SubmitTicketDialog(this).setVisible(true));
        sidebar.add(btnTickets);

        sidebar.add(Box.createVerticalGlue());

        // Member info card at bottom
        Member m = SessionManager.getInstance().getCurrentMember();
        JPanel infoCard = new JPanel(new BorderLayout(0, 4));
        infoCard.setBackground(new Color(0x18, 0x28, 0x38));
        infoCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel nameL = new JLabel(m.getFullName());
        nameL.setFont(UITheme.FONT_SMALL);
        nameL.setForeground(UITheme.PAPER);
        JLabel idL = new JLabel(m.getMemberCode() + " · " + m.getMemberType());
        idL.setFont(new Font("SansSerif", Font.PLAIN, 10));
        idL.setForeground(UITheme.INK_3);
        infoCard.add(nameL, BorderLayout.NORTH);
        infoCard.add(idL,   BorderLayout.SOUTH);
        sidebar.add(infoCard);
        return sidebar;
    }

    private void addNavLabel(JPanel p, String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(new Color(0x3A, 0x4E, 0x60));
        l.setBorder(new EmptyBorder(4, 16, 4, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
    }

    private JButton navBtn(String icon, String label) {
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
        return btn;
    }

    // ── Navigate ──────────────────────────────────────────────
    private void navigate(String page) {
        cardLayout.show(contentArea, page);
        for (JButton b : new JButton[]{btnBrowse, btnMyBooks, btnProfile}) {
            b.setBackground(UITheme.INK);
            b.setForeground(new Color(0x7A, 0x90, 0xA4));
            b.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 0));
        }
        JButton active = switch (page) {
            case "browse"  -> btnBrowse;
            case "mybooks" -> btnMyBooks;
            case "profile" -> btnProfile;
            default        -> btnBrowse;
        };
        active.setBackground(new Color(0x1E, 0x30, 0x44));
        active.setForeground(UITheme.PAPER);
        active.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.GOLD));

        if (page.equals("mybooks")) refreshMyBooks();
        if (page.equals("profile")) refreshProfile();
    }

    // ── Browse Books Panel ────────────────────────────────────
    private JPanel buildBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PAPER);
        panel.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("Browse Books"), BorderLayout.WEST);
        JLabel sub = new JLabel("View all books in the library catalogue");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0, 0, 12, 0));
        JTextField searchF = UITheme.textField("Search title, author…");
        searchF.setPreferredSize(new Dimension(260, 36));
        JButton searchBtn = UITheme.primaryBtn("Search");
        JButton resetBtn  = UITheme.outlineBtn("Show All");
        JButton reserveBtn = UITheme.goldBtn("📚 Reserve a Book");
        reserveBtn.addActionListener(e -> new ReserveBookDialog(this).setVisible(true));
        toolbar.add(searchF); toolbar.add(searchBtn);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(resetBtn);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(reserveBtn);

        String[] cols = {"Book ID","Title","Author","Genre","Available","Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(100);

        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                switch (v == null ? "" : v.toString()) {
                    case "Available" -> { l.setBackground(UITheme.EMERALD_LT); l.setForeground(UITheme.EMERALD); }
                    case "Borrowed"  -> { l.setBackground(UITheme.SKY_LT);     l.setForeground(UITheme.SKY); }
                    default          -> { l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        Runnable loadAll = () -> {
            model.setRowCount(0);
            bookService.getAllBooks().forEach(b -> model.addRow(new Object[]{
                String.format("BK%03d", b.getBookId()),
                b.getTitle(), b.getAuthorName(), b.getGenreName(),
                b.getAvailCopies(), b.getStatus()
            }));
        };
        loadAll.run();

        searchBtn.addActionListener(e -> {
            String kw = searchF.getText().trim();
            model.setRowCount(0);
            (kw.isEmpty() ? bookService.getAllBooks() : bookService.searchBooks(kw))
                .forEach(b -> model.addRow(new Object[]{
                    String.format("BK%03d", b.getBookId()),
                    b.getTitle(), b.getAuthorName(), b.getGenreName(),
                    b.getAvailCopies(), b.getStatus()
                }));
        });
        resetBtn.addActionListener(e -> { searchF.setText(""); loadAll.run(); });

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.PAPER);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(UITheme.scroll(table), BorderLayout.CENTER);

        JLabel note = new JLabel(
            "  ℹ  To borrow: visit the librarian with your Member ID and Book ID.  " +
            "To reserve: click '📚 Reserve a Book' above.");
        note.setFont(UITheme.FONT_SMALL); note.setForeground(UITheme.INK_3);
        note.setBorder(new EmptyBorder(10, 0, 0, 0));
        center.add(note, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    // ── My Borrowed Books Panel ───────────────────────────────
    private DefaultTableModel myBooksModel;
    private JLabel myBooksCount;

    private JPanel buildMyBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PAPER);
        panel.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("My Borrowed Books"), BorderLayout.WEST);
        myBooksCount = new JLabel(" ");
        myBooksCount.setFont(UITheme.FONT_SMALL); myBooksCount.setForeground(UITheme.INK_3);
        header.add(myBooksCount, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);

        String[] cols = {"Txn ID","Book Title","Borrow Date","Due Date","Status","Days Left"};
        myBooksModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(myBooksModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(4).setMaxWidth(90);
        table.getColumnModel().getColumn(5).setMaxWidth(90);

        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                switch (v == null ? "" : v.toString()) {
                    case "Active"   -> { l.setBackground(UITheme.SKY_LT);     l.setForeground(UITheme.SKY); }
                    case "Overdue"  -> { l.setBackground(UITheme.CRIMSON_LT); l.setForeground(UITheme.CRIMSON); }
                    case "Returned" -> { l.setBackground(UITheme.PAPER_2);    l.setForeground(UITheme.INK_3); }
                    default         -> { l.setBackground(UITheme.PAPER_2);    l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));
        panel.add(scroll, BorderLayout.CENTER);

        JLabel note = new JLabel("  ℹ  Return books to the librarian before the due date to avoid overdue status.");
        note.setFont(UITheme.FONT_SMALL); note.setForeground(UITheme.INK_3);
        note.setBorder(new EmptyBorder(10, 0, 0, 0));
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshMyBooks() {
        myBooksModel.setRowCount(0);
        Member m = SessionManager.getInstance().getCurrentMember();
        List<Transaction> txns = txnDAO.findByMember(m.getMemberId());
        int active = 0;
        for (Transaction t : txns) {
            String daysLeft = "—";
            if (t.getDueDate() != null && t.getReturnDate() == null) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(
                    java.time.LocalDate.now(), t.getDueDate());
                daysLeft = days >= 0 ? days + " days" : "Overdue";
                if (!"Returned".equals(t.getStatus())) active++;
            }
            myBooksModel.addRow(new Object[]{
                t.getTxnCode(), t.getBookTitle(),
                t.getBorrowDate() != null ? t.getBorrowDate().format(FMT) : "",
                t.getDueDate()    != null ? t.getDueDate().format(FMT)    : "",
                t.getStatus(), daysLeft
            });
        }
        myBooksCount.setText("Currently borrowed: " + active + " / 3  |  Total records: " + txns.size());
    }

    // ── Profile Panel ─────────────────────────────────────────
    private JPanel profileContent;

    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.PAPER);
        panel.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("My Profile"), BorderLayout.WEST);
        JLabel sub = new JLabel("Your library account details");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);

        profileContent = new JPanel(new GridBagLayout());
        profileContent.setBackground(UITheme.PAPER);
        panel.add(profileContent, BorderLayout.CENTER);
        return panel;
    }

    private void refreshProfile() {
        profileContent.removeAll();
        Member m = SessionManager.getInstance().getCurrentMember();
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        JPanel card = UITheme.card();
        card.setLayout(new GridLayout(0, 2, 12, 12));
        card.setPreferredSize(new Dimension(500, 300));

        String[][] fields = {
            {"Member ID",      m.getMemberCode()},
            {"Full Name",      m.getFullName()},
            {"Email",          m.getEmail()},
            {"Phone",          m.getPhone() != null ? m.getPhone() : "—"},
            {"National ID",    m.getNationalId()},
            {"Member Type",    m.getMemberType()},
            {"Join Date",      m.getJoinDate() != null ? m.getJoinDate().format(FMT) : "—"},
            {"Account Status", m.isActive() ? "✅ Active" : "❌ Inactive"},
        };

        for (String[] row : fields) {
            JLabel lbl = UITheme.fieldLabel(row[0]);
            JLabel val = new JLabel(row[1]);
            val.setFont(UITheme.FONT_BODY); val.setForeground(UITheme.INK);
            card.add(lbl); card.add(val);
        }

        g.gridx = 0; g.gridy = 0;
        profileContent.add(card, g);

        g.gridy = 1;
        JLabel note = new JLabel("ℹ  To update your details or reset your password, submit a Support Ticket.");
        note.setFont(UITheme.FONT_SMALL); note.setForeground(UITheme.INK_3);
        profileContent.add(note, g);

        g.gridy = 2;
        JButton ticketBtn = UITheme.goldBtn("🎫  Submit Support Ticket");
        ticketBtn.addActionListener(e -> new SubmitTicketDialog(this).setVisible(true));
        profileContent.add(ticketBtn, g);

        profileContent.revalidate();
        profileContent.repaint();
    }

    // ── Logout / Exit ─────────────────────────────────────────
    private void doLogout() {
        int r = JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            new AuthService().logout();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    private void confirmExit() {
        int r = JOptionPane.showConfirmDialog(this, "Exit the Library System?", "Confirm Exit",
            JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            com.lms.util.DatabaseManager.getInstance().shutdown();
            System.exit(0);
        }
    }
}
