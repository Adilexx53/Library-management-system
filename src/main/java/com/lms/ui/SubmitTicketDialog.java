package com.lms.ui;

import com.lms.dao.TicketDAO;
import com.lms.model.Member;
import com.lms.model.Ticket;
import com.lms.security.SessionManager;
import com.lms.util.ActivityLogger;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * SubmitTicketDialog — submit a support ticket.
 * Can be opened from the Login page (guest) or Member portal (logged in).
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class SubmitTicketDialog extends JDialog {

    private final TicketDAO ticketDAO = new TicketDAO();
    private final boolean   isLoggedIn;

    private JTextField     nameField;
    private JTextField     emailField;
    private JComboBox<String> topicBox;
    private JTextArea      messageArea;
    private JLabel         statusLabel;

    private static final String[] TOPICS = {
        "Password Reset", "Account Issue", "Book Query", "General", "Other"
    };

    public SubmitTicketDialog(Window owner) {
        super(owner, "Submit Support Ticket", ModalityType.APPLICATION_MODAL);
        this.isLoggedIn = SessionManager.getInstance().isMember();
        buildUI();
        setSize(480, 520);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAPER);
        root.setBorder(new EmptyBorder(24, 28, 20, 28));
        setContentPane(root);

        // Header
        JPanel hdr = new JPanel(new BorderLayout(0, 4));
        hdr.setBackground(UITheme.PAPER);
        hdr.setBorder(new EmptyBorder(0, 0, 18, 0));
        JLabel title = new JLabel("Submit a Support Ticket");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(UITheme.INK);
        JLabel sub = new JLabel("Our librarian will respond to your ticket as soon as possible.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.INK_3);
        hdr.add(title, BorderLayout.NORTH);
        hdr.add(sub,   BorderLayout.SOUTH);
        root.add(hdr, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.PAPER);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 8);

        nameField  = UITheme.textField("Your full name");
        emailField = UITheme.textField("Your email address");
        topicBox   = new JComboBox<>(TOPICS);
        topicBox.setFont(UITheme.FONT_BODY);

        messageArea = new JTextArea(5, 20);
        messageArea.setFont(UITheme.FONT_BODY);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PAPER_3, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        // Pre-fill if logged in
        if (isLoggedIn) {
            Member m = SessionManager.getInstance().getCurrentMember();
            nameField.setText(m.getFullName());
            nameField.setEditable(false);
            emailField.setText(m.getEmail());
            emailField.setEditable(false);
        }

        addRow(form, g, 0, "Full Name *",  nameField);
        addRow(form, g, 1, "Email *",      emailField);
        addRow(form, g, 2, "Topic *",      topicBox);

        g.gridy=3; g.gridx=0; g.weightx=0.35;
        form.add(UITheme.fieldLabel("Message *"), g);
        g.gridx=1; g.weightx=0.65;
        JScrollPane msgScroll = new JScrollPane(messageArea);
        msgScroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));
        form.add(msgScroll, g);

        root.add(form, BorderLayout.CENTER);

        // Bottom
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(UITheme.PAPER);
        south.setBorder(new EmptyBorder(12, 0, 0, 0));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.CRIMSON);
        south.add(statusLabel, BorderLayout.NORTH);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.PAPER);
        JButton cancel = UITheme.outlineBtn("Cancel");
        JButton submit = UITheme.goldBtn("Submit Ticket");
        cancel.addActionListener(e -> dispose());
        submit.addActionListener(e -> doSubmit());
        btns.add(cancel); btns.add(submit);
        south.add(btns, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(submit);
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy=row; g.gridx=0; g.weightx=0.35;
        form.add(UITheme.fieldLabel(label), g);
        g.gridx=1; g.weightx=0.65;
        form.add(field, g);
    }

    private void doSubmit() {
        statusLabel.setText(" ");
        String name    = nameField.getText().trim();
        String email   = emailField.getText().trim();
        String topic   = (String) topicBox.getSelectedItem();
        String message = messageArea.getText().trim();

        if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
            statusLabel.setText("Please fill in all required fields.");
            return;
        }
        if (!email.contains("@")) {
            statusLabel.setText("Please enter a valid email address.");
            return;
        }
        if (message.length() < 10) {
            statusLabel.setText("Please provide more detail in your message.");
            return;
        }

        Ticket ticket = new Ticket();
        ticket.setFullName(name);
        ticket.setEmail(email);
        ticket.setTopic(topic);
        ticket.setMessage(message);

        if (isLoggedIn) {
            ticket.setMemberId(SessionManager.getInstance().getCurrentMember().getMemberId());
        }

        if (ticketDAO.insert(ticket)) {
            ActivityLogger.info("TICKET", "Ticket submitted: " + topic, email,
                "Ticket ID: " + ticket.getTicketCode());
            JOptionPane.showMessageDialog(this,
                "✅  Ticket submitted successfully!\n\n" +
                "Ticket ID: " + ticket.getTicketCode() + "\n" +
                "Topic: " + topic + "\n\n" +
                "The librarian will respond to: " + email,
                "Ticket Submitted", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            statusLabel.setText("Failed to submit ticket. Please try again.");
        }
    }
}
