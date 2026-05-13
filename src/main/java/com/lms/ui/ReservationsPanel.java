package com.lms.ui;

import com.lms.dao.ReservationDAO;
import com.lms.model.Reservation;
import com.lms.security.SessionManager;
import com.lms.util.ActivityLogger;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ReservationsPanel — admin manages book reservation requests.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ReservationsPanel extends JPanel {

    private final ReservationDAO resDAO = new ReservationDAO();

    private JTable            table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private List<Reservation> allRes;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final String[] COLS = {
        "Res ID","Member","Book Title","Reserved On","Expires","Status","Action"
    };

    public ReservationsPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("Book Reservations"), BorderLayout.WEST);
        JLabel sub = new JLabel("Approve or cancel member book reservation requests");
        sub.setFont(UITheme.FONT_SMALL); sub.setForeground(UITheme.INK_3);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0, 0, 12, 0));
        statusFilter = new JComboBox<>(new String[]{"All","Pending","Approved","Cancelled","Fulfilled"});
        statusFilter.setFont(UITheme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(140, 36));
        statusFilter.addActionListener(e -> doFilter());
        JButton refreshBtn = UITheme.outlineBtn("↻ Refresh");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(new JLabel("Filter: ")); toolbar.add(statusFilter);
        toolbar.add(Box.createHorizontalStrut(8)); toolbar.add(refreshBtn);

        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(90);
        table.getColumnModel().getColumn(5).setMaxWidth(100);
        table.getColumnModel().getColumn(6).setMaxWidth(120);

        // Status badge renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v==null?"":v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL); l.setOpaque(true);
                switch(v==null?"":v.toString()) {
                    case "Pending"   -> { l.setBackground(new Color(0xFEF3E2)); l.setForeground(UITheme.ORANGE); }
                    case "Approved"  -> { l.setBackground(UITheme.EMERALD_LT); l.setForeground(UITheme.EMERALD); }
                    case "Cancelled" -> { l.setBackground(UITheme.CRIMSON_LT); l.setForeground(UITheme.CRIMSON); }
                    case "Fulfilled" -> { l.setBackground(UITheme.SKY_LT);     l.setForeground(UITheme.SKY); }
                    default          -> { l.setBackground(UITheme.PAPER_2);    l.setForeground(UITheme.INK_3); }
                }
                return l;
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        btnPanel.setBackground(UITheme.PAPER);
        JButton approveBtn  = UITheme.successBtn("✓ Approve");
        JButton cancelBtn   = UITheme.dangerBtn("✗ Cancel");
        JButton fulfillBtn  = UITheme.primaryBtn("✔ Mark Fulfilled");
        approveBtn.addActionListener(e -> updateStatus("Approved"));
        cancelBtn.addActionListener(e -> updateStatus("Cancelled"));
        fulfillBtn.addActionListener(e -> updateStatus("Fulfilled"));
        btnPanel.add(approveBtn); btnPanel.add(cancelBtn); btnPanel.add(fulfillBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.PAPER);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.add(btnPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        allRes = resDAO.findAll();
        loadRows(allRes);
    }

    private void doFilter() {
        if (allRes == null) return;
        String status = (String) statusFilter.getSelectedItem();
        loadRows("All".equals(status) ? allRes :
            allRes.stream().filter(r -> r.getStatus().equals(status)).toList());
    }

    private void loadRows(List<Reservation> list) {
        tableModel.setRowCount(0);
        for (Reservation r : list) {
            tableModel.addRow(new Object[]{
                r.getReservationCode(),
                r.getMemberCode() + " " + r.getMemberName(),
                r.getBookTitle(),
                r.getReservedDate() != null ? r.getReservedDate().format(FMT) : "",
                r.getExpiryDate() != null ? r.getExpiryDate().toString() : "",
                r.getStatus(), r.getStatus()
            });
        }
    }

    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a reservation."); return; }
        String code = (String) tableModel.getValueAt(row, 0);
        int resId = Integer.parseInt(code.substring(3));
        int adminId = SessionManager.getInstance().getCurrentUserId();
        if (resDAO.updateStatus(resId, newStatus, adminId)) {
            ActivityLogger.success("RESERVATION", "Reservation " + newStatus + ": " + code,
                SessionManager.getInstance().getDisplayName(), null);
            refresh();
        }
    }
}
