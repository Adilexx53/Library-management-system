package com.lms.ui;

import com.lms.dao.MemberDAO;
import com.lms.dao.TicketDAO;
import com.lms.model.Member;
import com.lms.model.Ticket;
import com.lms.security.PasswordUtil;
import com.lms.security.SessionManager;
import com.lms.service.MemberService;
import com.lms.util.ActivityLogger;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * TicketsPanel — admin view of all support tickets.
 * Also handles member password reset from here.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class TicketsPanel extends JPanel {

    private final TicketDAO     ticketDAO     = new TicketDAO();
    private final MemberService memberService = new MemberService();
    private final MemberDAO     memberDAO     = new MemberDAO();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private List<Ticket>      allTickets;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final String[] COLS = {
        "Ticket ID","Name","Email","Topic","Message Preview","Status","Submitted","Action"
    };

    public TicketsPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("Support Tickets"), BorderLayout.WEST);
        JLabel sub = new JLabel("Manage member support requests and password resets");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0, 0, 12, 0));

        statusFilter = new JComboBox<>(new String[]{"All","Open","In Progress","Resolved","Closed"});
        statusFilter.setFont(UITheme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(140, 36));
        statusFilter.addActionListener(e -> doFilter());

        JButton refreshBtn = UITheme.outlineBtn("↻ Refresh");
        JButton resetPwBtn = UITheme.goldBtn("🔑 Reset Member Password");
        refreshBtn.addActionListener(e -> refresh());
        resetPwBtn.addActionListener(e -> openResetPasswordDialog());

        toolbar.add(new JLabel("Filter: ")); toolbar.add(statusFilter);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(refreshBtn); toolbar.add(resetPwBtn);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(3).setMaxWidth(120);
        table.getColumnModel().getColumn(5).setMaxWidth(100);
        table.getColumnModel().getColumn(6).setMaxWidth(140);
        table.getColumnModel().getColumn(7).setMaxWidth(100);

        // Status badge renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v==null?"":v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                switch(v==null?"":v.toString()) {
                    case "Open"        -> { l.setBackground(UITheme.CRIMSON_LT);  l.setForeground(UITheme.CRIMSON); }
                    case "In Progress" -> { l.setBackground(new Color(0xFEF3E2)); l.setForeground(UITheme.ORANGE); }
                    case "Resolved"    -> { l.setBackground(UITheme.EMERALD_LT);  l.setForeground(UITheme.EMERALD); }
                    default            -> { l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        // Double-click to respond
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openRespondDialog();
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        btnPanel.setBackground(UITheme.PAPER);
        JButton respondBtn = UITheme.primaryBtn("✉  Respond to Ticket");
        respondBtn.addActionListener(e -> openRespondDialog());
        btnPanel.add(respondBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.PAPER);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.add(btnPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        allTickets = ticketDAO.findAll();
        loadRows(allTickets);
    }

    private void doFilter() {
        if (allTickets == null) return;
        String status = (String) statusFilter.getSelectedItem();
        List<Ticket> filtered = "All".equals(status) ? allTickets :
            allTickets.stream().filter(t -> t.getStatus().equals(status)).toList();
        loadRows(filtered);
    }

    private void loadRows(List<Ticket> list) {
        tableModel.setRowCount(0);
        for (Ticket t : list) {
            String preview = t.getMessage().length() > 50
                ? t.getMessage().substring(0, 50) + "…"
                : t.getMessage();
            tableModel.addRow(new Object[]{
                t.getTicketCode(), t.getFullName(), t.getEmail(),
                t.getTopic(), preview, t.getStatus(),
                t.getCreatedAt() != null ? t.getCreatedAt().format(FMT) : "",
                t.getStatus()
            });
        }
    }

    private Ticket getSelectedTicket() {
        int row = table.getSelectedRow();
        if (row < 0 || allTickets == null) return null;
        String code = (String) tableModel.getValueAt(row, 0);
        int id = Integer.parseInt(code.substring(3));
        return allTickets.stream().filter(t -> t.getTicketId() == id).findFirst().orElse(null);
    }

    // ── Respond to ticket dialog ──────────────────────────────
    private void openRespondDialog() {
        Ticket ticket = getSelectedTicket();
        if (ticket == null) { JOptionPane.showMessageDialog(this, "Please select a ticket."); return; }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
            "Respond to Ticket — " + ticket.getTicketCode(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(520, 520); dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAPER);
        root.setBorder(new EmptyBorder(24, 28, 20, 28));
        dlg.setContentPane(root);

        // Ticket details
        JPanel details = new JPanel(new GridLayout(0, 2, 8, 6));
        details.setBackground(UITheme.SKY_LT);
        details.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.SKY),
            new EmptyBorder(12, 14, 12, 14)));
        addDetail(details, "Ticket ID:",  ticket.getTicketCode());
        addDetail(details, "From:",       ticket.getFullName() + " <" + ticket.getEmail() + ">");
        addDetail(details, "Topic:",      ticket.getTopic());
        addDetail(details, "Status:",     ticket.getStatus());
        root.add(details, BorderLayout.NORTH);

        // Message
        JPanel mid = new JPanel(new BorderLayout(0, 10));
        mid.setBackground(UITheme.PAPER);
        mid.setBorder(new EmptyBorder(14, 0, 0, 0));

        JTextArea msgArea = new JTextArea(ticket.getMessage());
        msgArea.setFont(UITheme.FONT_BODY); msgArea.setEditable(false);
        msgArea.setLineWrap(true); msgArea.setWrapStyleWord(true);
        msgArea.setBackground(UITheme.PAPER_2);
        msgArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane msgScroll = new JScrollPane(msgArea);
        msgScroll.setBorder(BorderFactory.createTitledBorder("Member's Message"));
        msgScroll.setPreferredSize(new Dimension(0, 100));
        mid.add(msgScroll, BorderLayout.NORTH);

        JTextArea responseArea = new JTextArea(ticket.getAdminResponse() != null ? ticket.getAdminResponse() : "");
        responseArea.setFont(UITheme.FONT_BODY);
        responseArea.setLineWrap(true); responseArea.setWrapStyleWord(true);
        responseArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane resScroll = new JScrollPane(responseArea);
        resScroll.setBorder(BorderFactory.createTitledBorder("Your Response"));
        mid.add(resScroll, BorderLayout.CENTER);

        // Status selector
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusRow.setBackground(UITheme.PAPER);
        JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Open","In Progress","Resolved","Closed"});
        statusBox.setSelectedItem(ticket.getStatus());
        statusBox.setFont(UITheme.FONT_BODY);
        statusRow.add(UITheme.fieldLabel("Update Status:")); statusRow.add(statusBox);
        mid.add(statusRow, BorderLayout.SOUTH);
        root.add(mid, BorderLayout.CENTER);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setBackground(UITheme.PAPER);
        JButton cancel = UITheme.outlineBtn("Cancel");
        JButton send   = UITheme.goldBtn("Save Response");
        cancel.addActionListener(e -> dlg.dispose());
        send.addActionListener(e -> {
            String response = responseArea.getText().trim();
            String newStatus = (String) statusBox.getSelectedItem();
            int adminId = SessionManager.getInstance().getCurrentUserId();
            if (ticketDAO.updateStatus(ticket.getTicketId(), newStatus, response, adminId)) {
                ActivityLogger.success("TICKET", "Ticket responded: " + ticket.getTicketCode(),
                    SessionManager.getInstance().getDisplayName(),
                    "Status: " + newStatus + " | Email: " + ticket.getEmail());
                dlg.dispose(); refresh();
                JOptionPane.showMessageDialog(this, "Response saved successfully.");
            } else {
                JOptionPane.showMessageDialog(dlg, "Failed to save response.");
            }
        });
        btns.add(cancel); btns.add(send);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Reset member password ─────────────────────────────────
    private void openResetPasswordDialog() {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this),
            "Reset Member Password", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(420, 320); dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAPER);
        root.setBorder(new EmptyBorder(24, 28, 20, 28));
        dlg.setContentPane(root);

        JLabel title = new JLabel("Reset Member Password");
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(0, 0, 16, 0));
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.PAPER);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 8);

        JTextField memberIdField = UITheme.textField("e.g. MB001");
        JPasswordField newPassField = UITheme.passwordField();
        JPasswordField confirmField = UITheme.passwordField();
        JLabel infoLabel = new JLabel(" ");
        infoLabel.setFont(UITheme.FONT_SMALL);

        // Lookup member on blur
        memberIdField.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                String code = memberIdField.getText().trim().toUpperCase();
                if (code.startsWith("MB")) {
                    try {
                        int id = Integer.parseInt(code.substring(2));
                        Member m = memberDAO.findById(id);
                        if (m != null) {
                            infoLabel.setText("✓ " + m.getFullName() + " — " + m.getEmail());
                            infoLabel.setForeground(UITheme.EMERALD);
                        } else {
                            infoLabel.setText("Member not found.");
                            infoLabel.setForeground(UITheme.CRIMSON);
                        }
                    } catch (NumberFormatException ex) {
                        infoLabel.setText("Invalid format."); infoLabel.setForeground(UITheme.CRIMSON);
                    }
                }
            }
        });

        g.gridy=0; g.gridx=0; g.weightx=0.4; form.add(UITheme.fieldLabel("Member ID"), g);
        g.gridx=1; g.weightx=0.6; form.add(memberIdField, g);
        g.gridy=1; g.gridx=1; form.add(infoLabel, g);
        g.gridy=2; g.gridx=0; form.add(UITheme.fieldLabel("New Password"), g);
        g.gridx=1; form.add(newPassField, g);
        g.gridy=3; g.gridx=0; form.add(UITheme.fieldLabel("Confirm Password"), g);
        g.gridx=1; form.add(confirmField, g);
        root.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setBackground(UITheme.PAPER);
        JButton cancel = UITheme.outlineBtn("Cancel");
        JButton reset  = UITheme.goldBtn("Reset Password");
        cancel.addActionListener(e -> dlg.dispose());
        reset.addActionListener(e -> {
            String code    = memberIdField.getText().trim().toUpperCase();
            String newPass = new String(newPassField.getPassword());
            String confirm = new String(confirmField.getPassword());

            if (!code.startsWith("MB")) { JOptionPane.showMessageDialog(dlg,"Enter a valid Member ID (MB001)."); return; }
            if (newPass.length() < 6)   { JOptionPane.showMessageDialog(dlg,"Password must be at least 6 characters."); return; }
            if (!newPass.equals(confirm)){ JOptionPane.showMessageDialog(dlg,"Passwords do not match."); return; }

            try {
                int memberId = Integer.parseInt(code.substring(2));
                boolean ok = memberService.changeMemberPassword(memberId, newPass);
                if (ok) {
                    ActivityLogger.success("PASSWORD_RESET", "Password reset for member: " + code,
                        SessionManager.getInstance().getDisplayName(), null);
                    JOptionPane.showMessageDialog(dlg, "✅  Password reset successfully for " + code);
                    dlg.dispose();
                } else {
                    JOptionPane.showMessageDialog(dlg, "Reset failed. Check Member ID.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Invalid Member ID format.");
            }
        });
        btns.add(cancel); btns.add(reset);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addDetail(JPanel p, String label, String value) {
        JLabel l = new JLabel(label); l.setFont(UITheme.FONT_LABEL); l.setForeground(UITheme.INK_3);
        JLabel v = new JLabel(value); v.setFont(UITheme.FONT_BODY);  v.setForeground(UITheme.INK);
        p.add(l); p.add(v);
    }
}
