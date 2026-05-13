package com.lms.ui;

import com.lms.service.AuthService;
import com.lms.service.AuthService.LoginResult;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginFrame — entry point GUI.
 * Includes: Admin login, Member login, Register, Submit Ticket.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private JTextField     adminUserField;
    private JPasswordField adminPassField;
    private JTextField     memberEmailField;
    private JPasswordField memberPassField;
    private JTabbedPane    tabs;
    private JLabel         statusLabel;

    public LoginFrame() {
        super("Library Management System — Login");
        UITheme.applyTheme();
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.INK);
        setContentPane(root);
        root.add(buildBrandPanel(), BorderLayout.WEST);

        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UITheme.PAPER);
        formWrapper.setPreferredSize(new Dimension(400, 600));
        formWrapper.add(buildFormCard());
        root.add(formWrapper, BorderLayout.CENTER);
    }

    // ── Brand panel ───────────────────────────────────────────
    private JPanel buildBrandPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.INK);
        p.setPreferredSize(new Dimension(260, 600));
        p.setBorder(new EmptyBorder(40, 36, 40, 36));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 16, 0);

        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        p.add(icon, gbc);

        gbc.insets = new Insets(2, 0, 2, 0);
        JLabel title = new JLabel("<html>Library<br>Management<br>System</html>");
        title.setFont(new Font("Serif", Font.BOLD, 24));
        title.setForeground(UITheme.PAPER);
        p.add(title, gbc);

        gbc.insets = new Insets(4, 0, 2, 0);
        JLabel group = new JLabel("Simpsons Rule");
        group.setFont(UITheme.FONT_SMALL);
        group.setForeground(UITheme.GOLD);
        p.add(group, gbc);

        gbc.weighty = 1; p.add(new JLabel(), gbc); gbc.weighty = 0;

        JLabel ver = new JLabel("v2.0  |  2026");
        ver.setFont(UITheme.FONT_SMALL);
        ver.setForeground(new Color(0x4A, 0x5E, 0x70));
        p.add(ver, gbc);
        return p;
    }

    // ── Form card ─────────────────────────────────────────────
    private JPanel buildFormCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UITheme.PAPER);
        p.setBorder(new EmptyBorder(32, 36, 32, 36));
        p.setPreferredSize(new Dimension(360, 560));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Serif", Font.BOLD, 26));
        welcome.setForeground(UITheme.INK);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(welcome);
        p.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Sign in to access the library system");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.INK_3);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(sub);
        p.add(Box.createVerticalStrut(18));

        // Tabs
        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("Admin / Librarian", buildAdminTab());
        tabs.addTab("Member",             buildMemberTab());
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabs.setMaximumSize(new Dimension(360, 260));
        p.add(tabs);
        p.add(Box.createVerticalStrut(12));

        // Status
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.CRIMSON);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(statusLabel);
        p.add(Box.createVerticalStrut(4));

        // Sign In button
        JButton loginBtn = UITheme.goldBtn("Sign In  →");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.addActionListener(e -> doLogin());
        p.add(loginBtn);
        p.add(Box.createVerticalStrut(10));

        // Register button
        JButton regBtn = UITheme.outlineBtn("👤  New Member? Register here");
        regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        regBtn.addActionListener(e -> openRegistration());
        p.add(regBtn);
        p.add(Box.createVerticalStrut(8));

        // Submit Support Ticket button
        JButton ticketBtn = UITheme.outlineBtn("🎫  Submit Support Ticket");
        ticketBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        ticketBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        ticketBtn.addActionListener(e -> new SubmitTicketDialog(this).setVisible(true));
        p.add(ticketBtn);

        getRootPane().setDefaultButton(loginBtn);
        return p;
    }

    private JPanel buildAdminTab() {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 6));
        p.setBackground(UITheme.PAPER);
        p.setBorder(new EmptyBorder(14, 2, 10, 2));
        p.add(UITheme.fieldLabel("Username"));
        adminUserField = UITheme.textField("admin username");
        adminUserField.setText("admin");
        p.add(adminUserField);
        p.add(UITheme.fieldLabel("Password"));
        adminPassField = UITheme.passwordField();
        p.add(adminPassField);
        return p;
    }

    private JPanel buildMemberTab() {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 6));
        p.setBackground(UITheme.PAPER);
        p.setBorder(new EmptyBorder(14, 2, 10, 2));
        p.add(UITheme.fieldLabel("Email Address"));
        memberEmailField = UITheme.textField("your@email.com");
        p.add(memberEmailField);
        p.add(UITheme.fieldLabel("Password"));
        memberPassField = UITheme.passwordField();
        p.add(memberPassField);
        return p;
    }

    // ── Login ─────────────────────────────────────────────────
    private void doLogin() {
        statusLabel.setText(" ");
        boolean isAdmin = tabs.getSelectedIndex() == 0;
        if (isAdmin) {
            String user = adminUserField.getText().trim();
            String pass = new String(adminPassField.getPassword());
            if (user.isEmpty() || pass.isEmpty()) { status("Please enter username and password."); return; }
            handleResult(authService.loginAdmin(user, pass));
        } else {
            String email = memberEmailField.getText().trim();
            String pass  = new String(memberPassField.getPassword());
            if (email.isEmpty() || pass.isEmpty()) { status("Please enter email and password."); return; }
            handleResult(authService.loginMember(email, pass));
        }
    }

    private void handleResult(LoginResult result) {
        switch (result) {
            case SUCCESS_ADMIN -> {
                dispose();
                SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
            }
            case SUCCESS_MEMBER -> {
                dispose();
                SwingUtilities.invokeLater(() -> new MemberFrame().setVisible(true));
            }
            case INVALID_CREDENTIALS -> status("Invalid credentials. Please try again.");
            case ACCOUNT_INACTIVE    -> status("Account deactivated. Contact the librarian.");
            default                  -> status("Login failed. Check your connection.");
        }
    }

    private void openRegistration() {
        new RegisterMemberDialog(this, authService).setVisible(true);
    }

    private void status(String msg) { statusLabel.setText(msg); }
}
