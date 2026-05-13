package com.lms.ui;

import com.lms.model.Transaction;
import com.lms.service.TransactionService;
import com.lms.service.TransactionService.TxnResult;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * BorrowReturnPanel — process book borrow and return transactions.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class BorrowReturnPanel extends JPanel {

    private final TransactionService txnService = new TransactionService();

    // Borrow fields
    private JTextField borrowMemberField;
    private JTextField borrowBookField;
    private JLabel     borrowResultLabel;

    // Return fields
    private JTextField returnMemberField;
    private JTextField returnBookField;
    private JLabel     returnResultLabel;

    // Today's transactions table
    private DefaultTableModel todayModel;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public BorrowReturnPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0,0,20,0));
        header.add(UITheme.sectionTitle("Borrow / Return"), BorderLayout.WEST);
        JLabel sub = new JLabel("Enter Member ID (e.g. MB001) and Book ID (e.g. BK001)");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setBackground(UITheme.PAPER);

        // Two cards side by side
        JPanel cards = new JPanel(new GridLayout(1, 2, 20, 0));
        cards.setBackground(UITheme.PAPER);
        cards.add(buildBorrowCard());
        cards.add(buildReturnCard());
        body.add(cards, BorderLayout.NORTH);

        // Today's transactions
        body.add(buildTodayTable(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    // ── Borrow card ───────────────────────────────────────────
    private JPanel buildBorrowCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        // Coloured header
        JLabel hdr = new JLabel("  📤  Borrow a Book");
        hdr.setFont(UITheme.FONT_H3);
        hdr.setForeground(Color.WHITE);
        hdr.setBackground(UITheme.SKY);
        hdr.setOpaque(true);
        hdr.setBorder(new EmptyBorder(12, 16, 12, 16));
        card.add(hdr, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(18, 20, 18, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 8);

        borrowMemberField = UITheme.textField("e.g. MB001");
        borrowBookField   = UITheme.textField("e.g. BK001");

        addRow(body, g, 0, "Member ID", borrowMemberField);
        addRow(body, g, 1, "Book ID",   borrowBookField);

        g.gridy=2; g.gridx=0; g.gridwidth=2; g.insets=new Insets(12,0,0,0);
        JButton btn = UITheme.primaryBtn("Confirm Borrow");
        btn.setBackground(UITheme.SKY);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.addActionListener(e -> processBorrow());
        body.add(btn, g);

        g.gridy=3; g.insets=new Insets(10,0,0,0);
        borrowResultLabel = new JLabel(" ");
        borrowResultLabel.setFont(UITheme.FONT_SMALL);
        borrowResultLabel.setForeground(UITheme.EMERALD);
        body.add(borrowResultLabel, g);

        card.add(body, BorderLayout.CENTER);

        // Info footer
        JLabel info = new JLabel("  ℹ  Loan period: 14 days  |  Max 3 books per member");
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(UITheme.INK_3);
        info.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,UITheme.PAPER_2),
            new EmptyBorder(10,16,10,16)));
        info.setBackground(UITheme.PAPER);
        info.setOpaque(true);
        card.add(info, BorderLayout.SOUTH);
        return card;
    }

    // ── Return card ───────────────────────────────────────────
    private JPanel buildReturnCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        JLabel hdr = new JLabel("  📥  Return a Book");
        hdr.setFont(UITheme.FONT_H3);
        hdr.setForeground(Color.WHITE);
        hdr.setBackground(UITheme.EMERALD);
        hdr.setOpaque(true);
        hdr.setBorder(new EmptyBorder(12, 16, 12, 16));
        card.add(hdr, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(18, 20, 18, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 8);

        returnMemberField = UITheme.textField("e.g. MB001");
        returnBookField   = UITheme.textField("e.g. BK001");

        addRow(body, g, 0, "Member ID", returnMemberField);
        addRow(body, g, 1, "Book ID",   returnBookField);

        g.gridy=2; g.gridx=0; g.gridwidth=2; g.insets=new Insets(12,0,0,0);
        JButton btn = UITheme.successBtn("Confirm Return");
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.addActionListener(e -> processReturn());
        body.add(btn, g);

        g.gridy=3; g.insets=new Insets(10,0,0,0);
        returnResultLabel = new JLabel(" ");
        returnResultLabel.setFont(UITheme.FONT_SMALL);
        returnResultLabel.setForeground(UITheme.EMERALD);
        body.add(returnResultLabel, g);

        card.add(body, BorderLayout.CENTER);

        JLabel info = new JLabel("  ℹ  Enter exactly the same Member ID and Book ID");
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(UITheme.INK_3);
        info.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,UITheme.PAPER_2),
            new EmptyBorder(10,16,10,16)));
        info.setBackground(UITheme.PAPER);
        info.setOpaque(true);
        card.add(info, BorderLayout.SOUTH);
        return card;
    }

    // ── Today's transactions table ────────────────────────────
    private JPanel buildTodayTable() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        JLabel hdr = new JLabel("  📋  Today's Transactions");
        hdr.setFont(UITheme.FONT_H3);
        hdr.setForeground(UITheme.INK);
        hdr.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,UITheme.PAPER_2),
            new EmptyBorder(12,16,12,16)));
        card.add(hdr, BorderLayout.NORTH);

        String[] cols = {"Type","Member Code","Member Name","Book Title","Borrow Date","Due Date","Status"};
        todayModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(todayModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setMaxWidth(90);

        card.add(UITheme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy=row; g.gridx=0; g.gridwidth=1; g.weightx=0.35;
        form.add(UITheme.fieldLabel(label), g);
        g.gridx=1; g.weightx=0.65;
        form.add(field, g);
    }

    // ── Process borrow ────────────────────────────────────────
    private void processBorrow() {
        String mid = borrowMemberField.getText().trim().toUpperCase();
        String bid = borrowBookField.getText().trim().toUpperCase();
        if (mid.isEmpty() || bid.isEmpty()) {
            setResult(borrowResultLabel, "Please enter both Member ID and Book ID.", false);
            return;
        }
        int memberId = parseId(mid, "MB");
        int bookId   = parseId(bid, "BK");
        if (memberId < 0 || bookId < 0) {
            setResult(borrowResultLabel, "Invalid ID format. Use MB001 and BK001 style.", false);
            return;
        }
        TxnResult result = txnService.borrowBook(memberId, bookId);
        setResult(borrowResultLabel, result.message, result.success);
        if (result.success) {
            borrowMemberField.setText(""); borrowBookField.setText("");
            addToTodayTable(result.transaction, "Borrowed");
        }
    }

    // ── Process return ────────────────────────────────────────
    private void processReturn() {
        String mid = returnMemberField.getText().trim().toUpperCase();
        String bid = returnBookField.getText().trim().toUpperCase();
        if (mid.isEmpty() || bid.isEmpty()) {
            setResult(returnResultLabel, "Please enter both Member ID and Book ID.", false);
            return;
        }
        int memberId = parseId(mid, "MB");
        int bookId   = parseId(bid, "BK");
        if (memberId < 0 || bookId < 0) {
            setResult(returnResultLabel, "Invalid ID format. Use MB001 and BK001 style.", false);
            return;
        }
        TxnResult result = txnService.returnBook(memberId, bookId);
        setResult(returnResultLabel, result.message, result.success);
        if (result.success) {
            returnMemberField.setText(""); returnBookField.setText("");
            addToTodayTable(result.transaction, "Returned");
        }
    }

    private int parseId(String code, String prefix) {
        try {
            if (!code.startsWith(prefix)) return -1;
            return Integer.parseInt(code.substring(prefix.length()));
        } catch (NumberFormatException e) { return -1; }
    }

    private void setResult(JLabel label, String msg, boolean success) {
        label.setText("<html>" + msg.replace("\n","<br>") + "</html>");
        label.setForeground(success ? UITheme.EMERALD : UITheme.CRIMSON);
    }

    private void addToTodayTable(Transaction t, String type) {
        if (t == null) return;
        String due = t.getDueDate() != null ? t.getDueDate().format(FMT) : "—";
        String borrow = t.getBorrowDate() != null ? t.getBorrowDate().format(FMT) : LocalDate.now().format(FMT);
        todayModel.insertRow(0, new Object[]{
            type, t.getMemberCode(), t.getMemberName(), t.getBookTitle(), borrow, due, t.getStatus()
        });
    }

    public void refresh() {
        // Reload today's transactions
        todayModel.setRowCount(0);
        List<Transaction> all = txnService.getActiveTransactions();
        for (Transaction t : all) {
            if (t.getBorrowDate() != null && t.getBorrowDate().equals(LocalDate.now())) {
                String due = t.getDueDate() != null ? t.getDueDate().format(FMT) : "—";
                todayModel.addRow(new Object[]{
                    "Borrowed", t.getMemberCode(), t.getMemberName(),
                    t.getBookTitle(), t.getBorrowDate().format(FMT), due, t.getStatus()
                });
            }
        }
        borrowResultLabel.setText(" ");
        returnResultLabel.setText(" ");
    }
}
