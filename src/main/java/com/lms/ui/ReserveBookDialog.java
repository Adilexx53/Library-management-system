package com.lms.ui;

import com.lms.dao.ReservationDAO;
import com.lms.model.Book;
import com.lms.model.Reservation;
import com.lms.security.SessionManager;
import com.lms.service.BookService;
import com.lms.util.ActivityLogger;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * ReserveBookDialog — member submits a book reservation request.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ReserveBookDialog extends JDialog {

    private final ReservationDAO resDAO     = new ReservationDAO();
    private final BookService    bookService = new BookService();

    private JTextField     bookIdField;
    private JLabel         bookInfoLabel;
    private JTextArea      notesArea;
    private JLabel         statusLabel;

    public ReserveBookDialog(Window owner) {
        super(owner, "Reserve a Book", ModalityType.APPLICATION_MODAL);
        buildUI();
        setSize(460, 420);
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
        JLabel title = new JLabel("Reserve a Book");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(UITheme.INK);
        JLabel sub = new JLabel("Enter the Book ID to submit a reservation request to the librarian.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.INK_3);
        hdr.add(title, BorderLayout.NORTH);
        hdr.add(sub, BorderLayout.SOUTH);
        root.add(hdr, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.PAPER);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 8);

        // Book ID row with lookup button
        bookIdField = UITheme.textField("e.g. BK001");
        JButton lookupBtn = UITheme.outlineBtn("Look Up");
        lookupBtn.addActionListener(e -> lookupBook());

        JPanel bookRow = new JPanel(new BorderLayout(8, 0));
        bookRow.setBackground(UITheme.PAPER);
        bookRow.add(bookIdField, BorderLayout.CENTER);
        bookRow.add(lookupBtn, BorderLayout.EAST);

        g.gridy=0; g.gridx=0; g.weightx=0.35;
        form.add(UITheme.fieldLabel("Book ID *"), g);
        g.gridx=1; g.weightx=0.65;
        form.add(bookRow, g);

        // Book info display
        bookInfoLabel = new JLabel(" ");
        bookInfoLabel.setFont(UITheme.FONT_SMALL);
        bookInfoLabel.setForeground(UITheme.SKY);
        g.gridy=1; g.gridx=1;
        form.add(bookInfoLabel, g);

        // Notes
        notesArea = new JTextArea(3, 20);
        notesArea.setFont(UITheme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        g.gridy=2; g.gridx=0; g.weightx=0.35;
        form.add(UITheme.fieldLabel("Notes (optional)"), g);
        g.gridx=1; g.weightx=0.65;
        JScrollPane ns = new JScrollPane(notesArea);
        ns.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3));
        form.add(ns, g);

        // Info card
        g.gridy=3; g.gridx=0; g.gridwidth=2;
        JLabel info = new JLabel("<html><i>ℹ  Reservations are valid for 7 days. The librarian will " +
            "approve or cancel your request.</i></html>");
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(UITheme.INK_3);
        info.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 3, 1, 1, UITheme.SKY),
            new EmptyBorder(8, 10, 8, 10)));
        info.setBackground(UITheme.SKY_LT);
        info.setOpaque(true);
        form.add(info, g);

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
        JButton cancel  = UITheme.outlineBtn("Cancel");
        JButton reserve = UITheme.goldBtn("Submit Reservation");
        cancel.addActionListener(e -> dispose());
        reserve.addActionListener(e -> doReserve());
        btns.add(cancel); btns.add(reserve);
        south.add(btns, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);
    }

    private void lookupBook() {
        String idStr = bookIdField.getText().trim().toUpperCase();
        if (!idStr.startsWith("BK")) { bookInfoLabel.setText("Use format BK001"); return; }
        try {
            int bookId = Integer.parseInt(idStr.substring(2));
            Book book = bookService.getBook(bookId);
            if (book == null) {
                bookInfoLabel.setText("Book not found.");
                bookInfoLabel.setForeground(UITheme.CRIMSON);
            } else {
                bookInfoLabel.setText("📗 " + book.getTitle() + " — " + book.getAuthorName() +
                    " | " + book.getStatus());
                bookInfoLabel.setForeground(
                    "Available".equals(book.getStatus()) ? UITheme.EMERALD : UITheme.GOLD);
            }
        } catch (NumberFormatException e) {
            bookInfoLabel.setText("Invalid Book ID format.");
            bookInfoLabel.setForeground(UITheme.CRIMSON);
        }
    }

    private void doReserve() {
        statusLabel.setText(" ");
        String idStr = bookIdField.getText().trim().toUpperCase();
        if (!idStr.startsWith("BK")) { statusLabel.setText("Enter a valid Book ID (e.g. BK001)"); return; }

        int bookId;
        try { bookId = Integer.parseInt(idStr.substring(2)); }
        catch (NumberFormatException e) { statusLabel.setText("Invalid Book ID format."); return; }

        Book book = bookService.getBook(bookId);
        if (book == null) { statusLabel.setText("Book not found."); return; }

        int memberId = SessionManager.getInstance().getCurrentMember().getMemberId();
        String memberName = SessionManager.getInstance().getCurrentMember().getFullName();

        Reservation res = new Reservation();
        res.setBookId(bookId);
        res.setMemberId(memberId);
        res.setExpiryDate(LocalDate.now().plusDays(7));
        res.setNotes(notesArea.getText().trim());

        if (resDAO.insert(res)) {
            ActivityLogger.info("RESERVATION", "Book reserved: " + book.getTitle(),
                memberName, "Reservation ID: " + res.getReservationCode());
            JOptionPane.showMessageDialog(this,
                "✅  Reservation submitted!\n\n" +
                "Reservation ID: " + res.getReservationCode() + "\n" +
                "Book: " + book.getTitle() + "\n" +
                "Valid until: " + res.getExpiryDate() + "\n\n" +
                "The librarian will review your request.",
                "Reservation Submitted", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            statusLabel.setText("Failed to submit reservation. Please try again.");
        }
    }
}
