package com.lms.ui;

import com.lms.dao.AuthorDAO;
import com.lms.dao.GenreDAO;
import com.lms.model.Book;
import com.lms.service.BookService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

/**
 * BooksPanel — full book catalogue with add/edit/delete.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class BooksPanel extends JPanel {

    private final BookService bookService = new BookService();

    private JTable       table;
    private DefaultTableModel tableModel;
    private JTextField   searchField;
    private JComboBox<String> statusFilter;

    private static final String[] COLS = {
        "Book ID", "Title", "Author", "Genre", "ISBN", "Copies", "Available", "Status", "Added"
    };

    public BooksPanel() {
        setBackground(UITheme.PAPER);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(28, 28, 28, 28));
        buildUI();
    }

    private void buildUI() {
        // ── Header ───────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PAPER);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        header.add(UITheme.sectionTitle("Books Catalogue"), BorderLayout.WEST);
        JLabel sub = new JLabel("Manage all books in the library collection");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.INK_3);
        add(header, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        // ── Toolbar ──────────────────────────────────────────
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(UITheme.PAPER);
        toolbar.setBorder(new EmptyBorder(0, 0, 12, 0));

        searchField = UITheme.textField("Search title, author, ISBN…");
        searchField.setPreferredSize(new Dimension(280, 36));
        searchField.addActionListener(e -> doSearch());

        JButton searchBtn = UITheme.primaryBtn("Search");
        searchBtn.addActionListener(e -> doSearch());

        statusFilter = new JComboBox<>(new String[]{"All Status","Available","Borrowed","Reserved"});
        statusFilter.setFont(UITheme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(140, 36));
        statusFilter.addActionListener(e -> doSearch());

        JButton addBtn  = UITheme.goldBtn("+ Add Book");
        JButton resetBtn = UITheme.outlineBtn("Reset");
        addBtn.addActionListener(e -> openAddDialog());
        resetBtn.addActionListener(e -> { searchField.setText(""); statusFilter.setSelectedIndex(0); refresh(); });

        toolbar.add(searchField); toolbar.add(searchBtn);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(statusFilter);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(addBtn);
        toolbar.add(resetBtn);
        add(toolbar, BorderLayout.AFTER_LAST_LINE); // will be replaced below

        // ── Table ────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(70);
        table.getColumnModel().getColumn(6).setMaxWidth(80);
        table.getColumnModel().getColumn(7).setMaxWidth(100);
        table.getColumnModel().getColumn(8).setMaxWidth(100);

        // Status badge renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                l.setFont(UITheme.FONT_SMALL);
                l.setOpaque(true);
                String s = v == null ? "" : v.toString();
                switch (s) {
                    case "Available" -> { l.setBackground(UITheme.EMERALD_LT); l.setForeground(UITheme.EMERALD); }
                    case "Borrowed"  -> { l.setBackground(UITheme.SKY_LT);     l.setForeground(UITheme.SKY); }
                    case "Reserved"  -> { l.setBackground(new Color(0xFEF3E2)); l.setForeground(new Color(0xA0522D)); }
                    default          -> { l.setBackground(UITheme.PAPER_2);     l.setForeground(UITheme.INK_3); }
                }
                if (sel) { l.setBackground(UITheme.SKY_LT); l.setForeground(UITheme.SKY); }
                return l;
            }
        });

        // Double-click to edit
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openEditDialog();
            }
        });

        JScrollPane scroll = UITheme.scroll(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.PAPER_3, 1));

        // Action buttons below table
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        btnPanel.setBackground(UITheme.PAPER);
        JButton editBtn   = UITheme.outlineBtn("✎  Edit Selected");
        JButton deleteBtn = UITheme.dangerBtn("🗑  Delete");
        editBtn.addActionListener(e -> openEditDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        btnPanel.add(editBtn); btnPanel.add(deleteBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.PAPER);
        center.add(toolbar,  BorderLayout.NORTH);
        center.add(scroll,   BorderLayout.CENTER);
        center.add(btnPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    // ── Refresh / search ──────────────────────────────────────
    public void refresh() { loadBooks(bookService.getAllBooks()); }

    private void doSearch() {
        String kw     = searchField.getText().trim();
        String status = (String) statusFilter.getSelectedItem();
        List<Book> books = kw.isEmpty() ? bookService.getAllBooks() : bookService.searchBooks(kw);
        if (!"All Status".equals(status)) books = books.stream()
            .filter(b -> b.getStatus().equals(status)).toList();
        loadBooks(books);
    }

    private void loadBooks(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                String.format("BK%03d", b.getBookId()),
                b.getTitle(), b.getAuthorName(), b.getGenreName(),
                b.getIsbn(), b.getTotalCopies(), b.getAvailCopies(),
                b.getStatus(),
                b.getAddedDate() != null ? b.getAddedDate().toString() : ""
            });
        }
    }

    // ── Add dialog ────────────────────────────────────────────
    private void openAddDialog() {
        new BookDialog(SwingUtilities.getWindowAncestor(this), null, bookService).showAndRefresh(this);
    }

    // ── Edit dialog ───────────────────────────────────────────
    private void openEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a book to edit."); return; }
        String idStr = (String) tableModel.getValueAt(row, 0);
        int bookId   = Integer.parseInt(idStr.substring(2));
        Book book    = bookService.getBook(bookId);
        if (book == null) return;
        new BookDialog(SwingUtilities.getWindowAncestor(this), book, bookService).showAndRefresh(this);
    }

    // ── Delete ────────────────────────────────────────────────
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a book to delete."); return; }
        String title  = (String) tableModel.getValueAt(row, 1);
        String idStr  = (String) tableModel.getValueAt(row, 0);
        int bookId    = Integer.parseInt(idStr.substring(2));
        int confirm   = JOptionPane.showConfirmDialog(this,
            "Delete \"" + title + "\"?\nThis cannot be undone.", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (bookService.deleteBook(bookId)) { refresh(); showMsg("Book deleted."); }
            else showMsg("Cannot delete — the book may have active transactions.");
        }
    }

    private void showMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}


/**
 * BookDialog — add/edit book form dialog.
 */
class BookDialog {
    private final Window      owner;
    private final Book        existing;   // null = add mode
    private final BookService svc;

    private final AuthorDAO authorDAO = new AuthorDAO();
    private final GenreDAO  genreDAO  = new GenreDAO();

    BookDialog(Window owner, Book existing, BookService svc) {
        this.owner    = owner;
        this.existing = existing;
        this.svc      = svc;
    }

    void showAndRefresh(BooksPanel panel) {
        JDialog dlg = new JDialog(owner, existing == null ? "Add New Book" : "Edit Book",
            Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(500, 480);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.PAPER);
        root.setBorder(new EmptyBorder(24, 28, 20, 28));
        dlg.setContentPane(root);

        JLabel title = new JLabel(existing == null ? "Add New Book" : "Edit Book");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(0, 0, 16, 0));
        root.add(title, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.PAPER);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(5, 0, 5, 8);

        JTextField titleF  = UITheme.textField("Book title");
        JTextField isbnF   = UITheme.textField("ISBN");
        JSpinner   copiesS = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        copiesS.setFont(UITheme.FONT_BODY);

        Map<Integer,String> authors = authorDAO.findAllAsMap();
        Map<Integer,String> genres  = genreDAO.findAllAsMap();
        JComboBox<String> authorBox = new JComboBox<>(authors.values().toArray(new String[0]));
        JComboBox<String> genreBox  = new JComboBox<>(genres.values().toArray(new String[0]));
        authorBox.setFont(UITheme.FONT_BODY);
        genreBox.setFont(UITheme.FONT_BODY);

        Integer[] authorIds = authors.keySet().toArray(new Integer[0]);
        Integer[] genreIds  = genres.keySet().toArray(new Integer[0]);

        if (existing != null) {
            titleF.setText(existing.getTitle());
            isbnF.setText(existing.getIsbn());
            copiesS.setValue(existing.getTotalCopies());
            for (int i=0;i<authorIds.length;i++) if(authorIds[i]==existing.getAuthorId()) { authorBox.setSelectedIndex(i); break; }
            for (int i=0;i<genreIds.length;i++)  if(genreIds[i]==existing.getGenreId())  { genreBox.setSelectedIndex(i);  break; }
        }

        addRow(form, g, 0, "Title",   titleF);
        addRow(form, g, 1, "Author",  authorBox);
        addRow(form, g, 2, "Genre",   genreBox);
        addRow(form, g, 3, "ISBN",    isbnF);
        addRow(form, g, 4, "Copies",  copiesS);

        root.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.setBackground(UITheme.PAPER);
        JButton cancelBtn = UITheme.outlineBtn("Cancel");
        JButton saveBtn   = UITheme.goldBtn(existing == null ? "Add Book" : "Save Changes");
        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            String t    = titleF.getText().trim();
            String isbn = isbnF.getText().trim();
            int copies  = (Integer) copiesS.getValue();
            int selAuthor = authorBox.getSelectedIndex() >= 0 ? authorIds[authorBox.getSelectedIndex()] : 0;
            int selGenre  = genreBox.getSelectedIndex()  >= 0 ? genreIds[genreBox.getSelectedIndex()]   : 0;

            if (t.isEmpty() || isbn.isEmpty() || selAuthor == 0 || selGenre == 0) {
                JOptionPane.showMessageDialog(dlg, "Please fill in all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Book book = existing != null ? existing : new Book();
            book.setTitle(t); book.setIsbn(isbn); book.setTotalCopies(copies);
            book.setAuthorId(selAuthor); book.setGenreId(selGenre);

            boolean ok = existing == null ? svc.addBook(book) : svc.updateBook(book);
            if (ok) { dlg.dispose(); panel.refresh(); }
            else JOptionPane.showMessageDialog(dlg, "Save failed. ISBN may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        });
        btns.add(cancelBtn); btns.add(saveBtn);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0.3;
        JLabel lbl = UITheme.fieldLabel(label);
        form.add(lbl, g);
        g.gridx = 1; g.weightx = 0.7;
        form.add(field, g);
    }
}
