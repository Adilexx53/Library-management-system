package com.lms.ui;

import com.lms.service.AuthService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * RegisterMemberDialog — new member self-registration.
 * Used from both the Login screen and the Members panel.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class RegisterMemberDialog extends JDialog {

    private final AuthService authService;

    private JTextField     nameField;
    private JTextField     emailField;
    private JTextField     phoneField;
    private JTextField     natIdField;
    private JPasswordField passField;
    private JPasswordField confirmField;
    private JComboBox<String> typeBox;
    private JLabel         statusLabel;
    private JLabel         strengthLabel;

    public RegisterMemberDialog(Window owner, AuthService authService) {
        super(owner, "Register New Member", ModalityType.APPLICATION_MODAL);
        this.authService = authService;
        buildUI();
        setSize(500, 580);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.PAPER);
        root.setBorder(new EmptyBorder(28, 32, 20, 32));
        setContentPane(root);

        // Title
        JLabel title = new JLabel("Create Member Account");
        title.setFont(new Font("Serif", Font.BOLD, 22));
        title.setForeground(UITheme.INK);
        JLabel sub = new JLabel("Fill in the details below to register a new library member.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.INK_3);
        JPanel hdr = new JPanel(new BorderLayout(0,4));
        hdr.setBackground(UITheme.PAPER);
        hdr.setBorder(new EmptyBorder(0,0,18,0));
        hdr.add(title, BorderLayout.NORTH);
        hdr.add(sub,   BorderLayout.SOUTH);
        root.add(hdr, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.PAPER);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 8);
        g.weightx = 1.0;

        nameField    = UITheme.textField("Full legal name");
        emailField   = UITheme.textField("email@example.com");
        phoneField   = UITheme.textField("e.g. 0712 345 678 (optional)");
        natIdField   = UITheme.textField("National ID or Student ID");
        passField    = UITheme.passwordField();
        confirmField = UITheme.passwordField();
        typeBox      = new JComboBox<>(new String[]{"Student","Staff","Public"});
        typeBox.setFont(UITheme.FONT_BODY);

        strengthLabel = new JLabel(" ");
        strengthLabel.setFont(UITheme.FONT_SMALL);

        passField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) {
                String pw = new String(passField.getPassword());
                String s  = com.lms.security.PasswordUtil.strengthLabel(pw);
                strengthLabel.setText("Strength: " + s);
                strengthLabel.setForeground(switch(s) {
                    case "Strong" -> UITheme.EMERALD;
                    case "Good"   -> new Color(0x27,0x8B,0x40);
                    case "Fair"   -> UITheme.GOLD;
                    default       -> UITheme.CRIMSON;
                });
            }
        });

        addRow(form, g, 0, "Full Name *",    nameField);
        addRow(form, g, 1, "Email *",        emailField);
        addRow(form, g, 2, "Phone",          phoneField);
        addRow(form, g, 3, "National / Student ID *", natIdField);
        addRow(form, g, 4, "Member Type",    typeBox);
        addRow(form, g, 5, "Password *",     passField);

        g.gridy=6; g.gridx=1; form.add(strengthLabel, g);

        addRow(form, g, 7, "Confirm Password *", confirmField);
        root.add(form, BorderLayout.CENTER);

        // Status + buttons
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(UITheme.PAPER);
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.CRIMSON);
        south.add(statusLabel, BorderLayout.NORTH);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.PAPER);
        JButton cancel   = UITheme.outlineBtn("Cancel");
        JButton register = UITheme.goldBtn("Register");
        cancel.addActionListener(e -> dispose());
        register.addActionListener(e -> doRegister());
        btns.add(cancel); btns.add(register);
        south.add(btns, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(register);
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy=row; g.gridx=0; g.weightx=0.38;
        form.add(UITheme.fieldLabel(label), g);
        g.gridx=1; g.weightx=0.62;
        form.add(field, g);
    }

    private void doRegister() {
        statusLabel.setText(" ");
        String name    = nameField.getText().trim();
        String email   = emailField.getText().trim();
        String phone   = phoneField.getText().trim();
        String natId   = natIdField.getText().trim();
        String type    = (String) typeBox.getSelectedItem();
        String pass    = new String(passField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || natId.isEmpty() || pass.isEmpty()) {
            status("Please fill in all required fields (*).");
            return;
        }
        if (!pass.equals(confirm)) { status("Passwords do not match."); return; }
        if (pass.length() < 6)     { status("Password must be at least 6 characters."); return; }

        AuthService.RegistrationResult result =
            authService.registerMember(name, email, phone.isEmpty() ? null : phone, natId, type, pass);

        if (result.success) {
            JOptionPane.showMessageDialog(this, result.message, "Registration Successful",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            status(result.message);
        }
    }

    private void status(String msg) { statusLabel.setText(msg); }
}
