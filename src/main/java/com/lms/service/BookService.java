package com.lms.service;

import com.lms.dao.AuditDAO;
import com.lms.dao.BookDAO;
import com.lms.model.Book;
import com.lms.security.SessionManager;

import java.util.List;

/**
 * BookService — business logic for book management.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class BookService {

    private final BookDAO  bookDAO = new BookDAO();
    private final AuditDAO audit   = new AuditDAO();

    public List<Book> getAllBooks()                   { return bookDAO.findAll(); }
    public List<Book> searchBooks(String kw)          { return bookDAO.search(kw); }
    public Book       getBook(int id)                 { return bookDAO.findById(id); }
    public int        countTotal()                    { return bookDAO.countTotal(); }
    public int        countAvailable()                { return bookDAO.countAvailable(); }

    public boolean addBook(Book book) {
        boolean ok = bookDAO.insert(book);
        if (ok) audit.log("BOOK_ADDED",
            SessionManager.getInstance().getDisplayName(),
            "Title: " + book.getTitle() + " ISBN: " + book.getIsbn());
        return ok;
    }

    public boolean updateBook(Book book) {
        boolean ok = bookDAO.update(book);
        if (ok) audit.log("BOOK_UPDATED",
            SessionManager.getInstance().getDisplayName(), "BookID: " + book.getBookId());
        return ok;
    }

    public boolean deleteBook(int bookId) {
        boolean ok = bookDAO.delete(bookId);
        if (ok) audit.log("BOOK_DELETED",
            SessionManager.getInstance().getDisplayName(), "BookID: " + bookId);
        return ok;
    }

    // Validation helper
    public String validate(Book book) {
        if (book.getTitle()  == null || book.getTitle().trim().isEmpty())  return "Title is required.";
        if (book.getIsbn()   == null || book.getIsbn().trim().isEmpty())   return "ISBN is required.";
        if (book.getAuthorId() <= 0)  return "Please select an author.";
        if (book.getGenreId()  <= 0)  return "Please select a genre.";
        if (book.getTotalCopies() < 1) return "Copies must be at least 1.";
        return null; // null = valid
    }
}
