package com.lms.dao;

import com.lms.model.Book;
import com.lms.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * BookDAO — JDBC data access for the books table.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class BookDAO {

    private static final Logger LOG = Logger.getLogger(BookDAO.class.getName());

    private static final String SELECT_ALL =
        "SELECT b.book_id, b.title, b.author_id, " +
        "       CONCAT(a.first_name,' ',a.last_name) AS author_name, " +
        "       b.genre_id, g.genre_name, b.isbn, " +
        "       b.total_copies, b.avail_copies, b.status, b.added_date " +
        "FROM books b " +
        "JOIN authors a ON b.author_id = a.author_id " +
        "JOIN genres  g ON b.genre_id  = g.genre_id ";

    // ── FIND ALL ─────────────────────────────────────────────
    public List<Book> findAll() {
        List<Book> list = new ArrayList<>();
        String sql = SELECT_ALL + "ORDER BY b.title";
        try (PreparedStatement ps = db().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findAll books failed", e);
        }
        return list;
    }

    // ── SEARCH ───────────────────────────────────────────────
    public List<Book> search(String keyword) {
        List<Book> list = new ArrayList<>();
        String sql = SELECT_ALL +
            "WHERE b.title LIKE ? " +
            "   OR CONCAT(a.first_name,' ',a.last_name) LIKE ? " +
            "   OR b.isbn LIKE ? " +
            "ORDER BY b.title";
        String kw = "%" + keyword + "%";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "search books failed", e);
        }
        return list;
    }

    // ── FIND BY ID ───────────────────────────────────────────
    public Book findById(int bookId) {
        String sql = SELECT_ALL + "WHERE b.book_id = ?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById book failed", e);
        }
        return null;
    }

    // ── INSERT ───────────────────────────────────────────────
    public boolean insert(Book book) {
        String sql = "INSERT INTO books (title, author_id, genre_id, isbn, total_copies, avail_copies, status, added_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'Available', ?)";
        try (PreparedStatement ps = db().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setInt   (2, book.getAuthorId());
            ps.setInt   (3, book.getGenreId());
            ps.setString(4, book.getIsbn());
            ps.setInt   (5, book.getTotalCopies());
            ps.setInt   (6, book.getTotalCopies());
            ps.setDate  (7, Date.valueOf(LocalDate.now()));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) book.setBookId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insert book failed", e);
        }
        return false;
    }

    // ── UPDATE ───────────────────────────────────────────────
    public boolean update(Book book) {
        String sql = "UPDATE books SET title=?, author_id=?, genre_id=?, isbn=?, total_copies=? WHERE book_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setInt   (2, book.getAuthorId());
            ps.setInt   (3, book.getGenreId());
            ps.setString(4, book.getIsbn());
            ps.setInt   (5, book.getTotalCopies());
            ps.setInt   (6, book.getBookId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "update book failed", e);
        }
        return false;
    }

    // ── DELETE ───────────────────────────────────────────────
    public boolean delete(int bookId) {
        String sql = "DELETE FROM books WHERE book_id = ?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "delete book failed (may have active transactions)", e);
        }
        return false;
    }

    // ── UPDATE AVAILABILITY (used by TransactionService) ─────
    public boolean decrementAvail(int bookId) {
        String sql = "UPDATE books SET avail_copies = avail_copies - 1, " +
                     "status = CASE WHEN avail_copies - 1 = 0 THEN 'Borrowed' ELSE 'Available' END " +
                     "WHERE book_id = ? AND avail_copies > 0";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "decrementAvail failed", e);
        }
        return false;
    }

    public boolean incrementAvail(int bookId) {
        String sql = "UPDATE books SET avail_copies = avail_copies + 1, status = 'Available' " +
                     "WHERE book_id = ? AND avail_copies < total_copies";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "incrementAvail failed", e);
        }
        return false;
    }

    // ── COUNTS ───────────────────────────────────────────────
    public int countTotal()     { return countWhere("1=1"); }
    public int countAvailable() { return countWhere("status = 'Available'"); }
    public int countBorrowed()  { return countWhere("status = 'Borrowed'"); }

    private int countWhere(String cond) {
        try (Statement st = db().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM books WHERE " + cond)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "count failed", e);
        }
        return 0;
    }

    // ── MAPPER ───────────────────────────────────────────────
    private Book map(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId     (rs.getInt   ("book_id"));
        b.setTitle      (rs.getString("title"));
        b.setAuthorId   (rs.getInt   ("author_id"));
        b.setAuthorName (rs.getString("author_name"));
        b.setGenreId    (rs.getInt   ("genre_id"));
        b.setGenreName  (rs.getString("genre_name"));
        b.setIsbn       (rs.getString("isbn"));
        b.setTotalCopies(rs.getInt   ("total_copies"));
        b.setAvailCopies(rs.getInt   ("avail_copies"));
        b.setStatus     (rs.getString("status"));
        Date d = rs.getDate("added_date");
        if (d != null) b.setAddedDate(d.toLocalDate());
        return b;
    }

    private Connection db() { return DatabaseManager.getInstance().getConnection(); }
}
