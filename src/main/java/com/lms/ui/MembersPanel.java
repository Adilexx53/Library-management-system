package com.lms.ui;

import com.lms.model.Member;
import com.lms.service.AuthService;
import com.lms.service.MemberService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MembersPanel — member CRUD with register/edit/deactivate.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class MembersPanel extends JPanel {

    private final MemberService memberService = new MemberService();
    private final AuthService   authService   = new AuthService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;

    private static final String[] COLS = {
        "Member ID","Full Name","Type","Email","Phone","Join Date","Borrows","Status"
    };

    public MembersPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0,0,18,0));
        header.add(UITheme.sectionTitle("Members"), BorderLayout.WEST);
        JLabel sub = new JLabel("Manage library membership accounts");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0,0,12,0));
        searchField = UITheme.textField("Search name, email, ID…");
        searchField.setPreferredSize(new Dimension(280, 36));
        searchField.addActionListener(e -> doSearch());
        JButton searchBtn = UITheme.primaryBtn("Search");
        searchBtn.addActionListener(e -> doSearch());
        JButton addBtn    = UITheme.goldBtn("+ Register Member");
        JButton resetBtn  = UITheme.outlineBtn("Reset");
        addBtn.addActionListener(e -> openRegisterDialog());
        resetBtn.addActionListener(e -> { searchField.setText(""); refresh(); });
        toolbar.add(searchField); toolbar.add(searchBtn);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(addBtn); toolbar.add(resetBtn);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(2).setMaxWidth(80);
        table.getColumnModel().getColumn(6).setMaxWidth(70);
        table.getColumnModel().getColumn(7).setMaxWidth(90);

        // Status badge renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                String s = v == null ? "" : v.toString().toLowerCase();
                switch (s) {
                    case "active"  -> { l.setBackground(UITheme.EMERALD_LT); l.setForeground(UITheme.EMERALD); }
                    case "overdue" -> { l.setBackground(UITheme.CRIMSON_LT);  l.setForeground(UITheme.CRIMSON); }
                    default        -> { l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        // Member type badge renderer
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                String s = v == null ? "" : v.toString();
                switch (s) {
                    case "Student" -> { l.setBackground(UITheme.SKY_LT); l.setForeground(UITheme.SKY); }
                    case "Staff"   -> { l.setBackground(new Color(0xF0,0xE8,0xFF)); l.setForeground(new Color(0x6B,0x3F,0xA0)); }
                    default        -> { l.setBackground(UITheme.PAPER_2); l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openEditDialog();
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        // Bottom buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        btnPanel.setBackground(UITheme.PAPER);
        JButton editBtn   = UITheme.outlineBtn("✎  Edit");
        JButton deactBtn  = UITheme.dangerBtn("Deactivate");
        JButton actBtn    = UITheme.successBtn("Activate");
        editBtn.addActionListener(e -> openEditDialog());
        deactBtn.addActionListener(e -> deactivate());
        actBtn.addActionListener(e -> activate());
        btnPanel.add(editBtn); btnPanel.add(deactBtn); btnPanel.add(actBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.PAPER);
        center.add(toolbar,  BorderLayout.NORTH);
        center.add(scroll,   BorderLayout.CENTER);
        center.add(btnPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() { loadMembers(memberService.getAllMembers()); }

    private void doSearch() {
        String kw = searchField.getText().trim();
        loadMembers(kw.isEmpty() ? memberService.getAllMembers() : memberService.searchMembers(kw));
    }

    private void loadMembers(List<Member> members) {
        tableModel.setRowCount(0);
        for (Member m : members) {
            String status = !m.isActive() ? "Inactive" : m.getActiveBorrows() > 0 ? "Active" : "Active";
            tableModel.addRow(new Object[]{
                m.getMemberCode(), m.getFullName(), m.getMemberType(),
                m.getEmail(), m.getPhone() != null ? m.getPhone() : "—",
                m.getJoinDate() != null ? m.getJoinDate().toString() : "",
                m.getActiveBorrows(),
                m.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private int getSelectedMemberId() {
        int row = table.getSelectedRow();
        if (row < 0) return -1;
        String code = (String) tableModel.getValueAt(row, 0);
        return Integer.parseInt(code.substring(2));
    }

    private void openRegisterDialog() {
        RegisterMemberDialog dlg = new RegisterMemberDialog(
            SwingUtilities.getWindowAncestor(this), authService);
        dlg.setVisible(true);
        refresh();
    }

    private void openEditDialog() {
        int id = getSelectedMemberId();
        if (id < 0) { JOptionPane.showMessageDialog(this, "Select a member first."); return; }
        Member m = memberService.getMember(id);
        if (m == null) return;
        new EditMemberDialog(SwingUtilities.getWindowAncestor(this), m, memberService)
            .showAndRefresh(this);
    }

    private void deactivate() {
        int id = getSelectedMemberId();
        if (id < 0) { JOptionPane.showMessageDialog(this, "Select a member first."); return; }
        int r = JOptionPane.showConfirmDialog(this, "Deactivate this member account?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) { memberService.deactivateMember(id); refresh(); }
    }

    private void activate() {
        int id = getSelectedMemberId();
        if (id < 0) { JOptionPane.showMessageDialog(this, "Select a member first."); return; }
        memberService.activateMember(id); refresh();
    }
}


/** Edit Member Dialog */
class EditMemberDialog {
    private final Window        owner;
    private final Member        member;
    private final MemberService svc;

    EditMemberDialog(Window owner, Member member, MemberService svc) {
        this.owner = owner; this.member = member; this.svc = svc;
    }

    void showAndRefresh(MembersPanel panel) {
        JDialog dlg = new JDialog(owner, "Edit Member", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(460, 420); dlg.setLocationRelativeTo(owner);
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(UITheme.PAPER);
        root.setBorder(new EmptyBorder(24, 28, 20, 28)); dlg.setContentPane(root);

        JLabel title = new JLabel("Edit Member — " + member.getMemberCode());
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(0,0,16,0));
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBackground(UITheme.PAPER);
        JTextField nameF   = UITheme.textField("Full name");   nameF.setText(member.getFullName());
        JTextField emailF  = UITheme.textField("Email");       emailF.setText(member.getEmail());
        JTextField phoneF  = UITheme.textField("Phone");       phoneF.setText(member.getPhone() != null ? member.getPhone() : "");
        JTextField natIdF  = UITheme.textField("National ID"); natIdF.setText(member.getNationalId());
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Student","Staff","Public"});
        typeBox.setSelectedItem(member.getMemberType());

        form.add(UITheme.fieldLabel("Full Name"));  form.add(nameF);
        form.add(UITheme.fieldLabel("Email"));      form.add(emailF);
        form.add(UITheme.fieldLabel("Phone"));      form.add(phoneF);
        form.add(UITheme.fieldLabel("National ID")); form.add(natIdF);
        form.add(UITheme.fieldLabel("Member Type")); form.add(typeBox);
        root.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setBackground(UITheme.PAPER);
        JButton cancel = UITheme.outlineBtn("Cancel");
        JButton save   = UITheme.goldBtn("Save Changes");
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            member.setFullName(nameF.getText().trim());
            member.setEmail(emailF.getText().trim());
            member.setPhone(phoneF.getText().trim());
            member.setNationalId(natIdF.getText().trim());
            member.setMemberType((String) typeBox.getSelectedItem());
            String err = svc.validate(member);
            if (err != null) { JOptionPane.showMessageDialog(dlg, err); return; }
            if (svc.updateMember(member)) { dlg.dispose(); panel.refresh(); }
            else JOptionPane.showMessageDialog(dlg, "Update failed.");
        });
        btns.add(cancel); btns.add(save);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }
}
