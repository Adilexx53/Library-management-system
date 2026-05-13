package com.lms.ui;

import com.lms.model.Transaction;
import com.lms.service.TransactionService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * RecordsPanel — transaction history with search, filter, quick-return.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class RecordsPanel extends JPanel {

    private final TransactionService txnService = new TransactionService();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JTextField        searchField;
    private JComboBox<String> statusFilter;

    private List<Transaction> allTxns;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final String[] COLS = {
        "Txn ID","Member","Book","Borrow Date","Due Date","Return Date","Status","Action"
    };

    public RecordsPanel() {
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
        header.add(UITheme.sectionTitle("Transaction Records"), BorderLayout.WEST);
        JLabel sub = new JLabel("Full borrowing and return history");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0,0,12,0));

        searchField = UITheme.textField("Search member or book…");
        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.addActionListener(e -> doFilter());

        JButton searchBtn = UITheme.primaryBtn("Search");
        searchBtn.addActionListener(e -> doFilter());

        statusFilter = new JComboBox<>(new String[]{"All Status","Active","Returned","Overdue"});
        statusFilter.setFont(UITheme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(140, 36));
        statusFilter.addActionListener(e -> doFilter());

        JButton resetBtn  = UITheme.outlineBtn("Reset");
        JButton exportBtn = UITheme.outlineBtn("Export CSV");
        resetBtn.addActionListener(e -> { searchField.setText(""); statusFilter.setSelectedIndex(0); refresh(); });
        exportBtn.addActionListener(e -> exportCSV());

        toolbar.add(searchField); toolbar.add(searchBtn);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(statusFilter);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(resetBtn); toolbar.add(exportBtn);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(6).setMaxWidth(90);
        table.getColumnModel().getColumn(7).setMaxWidth(130);

        // Status badge renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v==null?"":v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                String s = v==null?"":v.toString();
                switch(s) {
                    case "Active"   ->{ l.setBackground(UITheme.SKY_LT);      l.setForeground(UITheme.SKY); }
                    case "Returned" ->{ l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                    case "Overdue"  ->{ l.setBackground(UITheme.CRIMSON_LT);  l.setForeground(UITheme.CRIMSON); }
                    default         ->{ l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        // Action column renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ActionEditor());

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (col == 7 && row >= 0) {
                    String status = (String) tableModel.getValueAt(row, 6);
                    if (!"Returned".equals(status)) quickReturn(row);
                }
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        // Summary bar
        JLabel summaryLabel = new JLabel(" ");
        summaryLabel.setFont(UITheme.FONT_SMALL);
        summaryLabel.setForeground(UITheme.INK_3);
        summaryLabel.setBorder(new EmptyBorder(8,0,0,0));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.PAPER);
        center.add(toolbar,      BorderLayout.NORTH);
        center.add(scroll,       BorderLayout.CENTER);
        center.add(summaryLabel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        txnService.refreshOverdues();
        allTxns = txnService.getAllTransactions();
        loadRows(allTxns);
    }

    private void doFilter() {
        if (allTxns == null) return;
        String kw     = searchField.getText().trim().toLowerCase();
        String status = (String) statusFilter.getSelectedItem();
        List<Transaction> filtered = allTxns.stream()
            .filter(t -> kw.isEmpty() ||
                t.getMemberName().toLowerCase().contains(kw) ||
                t.getBookTitle().toLowerCase().contains(kw) ||
                t.getMemberCode().toLowerCase().contains(kw))
            .filter(t -> "All Status".equals(status) || t.getStatus().equals(status))
            .toList();
        loadRows(filtered);
    }

    private void loadRows(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{
                t.getTxnCode(),
                t.getMemberCode() + "  " + t.getMemberName(),
                t.getBookTitle(),
                t.getBorrowDate() != null ? t.getBorrowDate().format(FMT) : "",
                t.getDueDate()    != null ? t.getDueDate().format(FMT)    : "",
                t.getReturnDate() != null ? t.getReturnDate().format(FMT) : "—",
                t.getStatus(),
                t.getStatus()   // value for action column
            });
        }
    }

    private void quickReturn(int viewRow) {
        String txnCode = (String) tableModel.getValueAt(viewRow, 0);
        // Find transaction
        if (allTxns == null) return;
        int txnId = Integer.parseInt(txnCode.substring(1));
        int confirm = JOptionPane.showConfirmDialog(this,
            "Process return for transaction " + txnCode + "?", "Confirm Return",
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // Find book and member from this row
            String memberStr = (String) tableModel.getValueAt(viewRow, 1);
            String memberCode = memberStr.substring(0, 5).trim(); // MB001
            int memberId = Integer.parseInt(memberCode.substring(2));
            // Get the txn to find bookId
            Transaction txn = allTxns.stream()
                .filter(t -> t.getTxnId() == txnId).findFirst().orElse(null);
            if (txn != null) {
                txnService.returnBook(memberId, txn.getBookId());
                refresh();
                JOptionPane.showMessageDialog(this, "Return processed successfully.", "Done",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void exportCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("transactions_" + LocalDate.now() + ".csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            com.lms.report.ReportService rs = new com.lms.report.ReportService();
            String result = rs.exportTransactionsCSV(fc.getSelectedFile().getAbsolutePath());
            JOptionPane.showMessageDialog(this, result, "Export", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ── Action cell renderers ─────────────────────────────────
    static class ActionRenderer implements TableCellRenderer {
        private final JButton returnBtn = UITheme.successBtn("Process Return");
        private final JLabel  doneLabel;
        ActionRenderer() {
            returnBtn.setFont(UITheme.FONT_SMALL);
            doneLabel = new JLabel("—", SwingConstants.CENTER);
            doneLabel.setFont(UITheme.FONT_SMALL); doneLabel.setForeground(UITheme.INK_3);
        }
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            String status = v==null?"":v.toString();
            return "Returned".equals(status) ? doneLabel : returnBtn;
        }
    }

    static class ActionEditor extends DefaultCellEditor {
        ActionEditor() { super(new JCheckBox()); }
        @Override public Component getTableCellEditorComponent(
                JTable t, Object v, boolean sel, int row, int col) {
            return "Returned".equals(v) ? new JLabel("—") : UITheme.successBtn("Process Return");
        }
    }
}
