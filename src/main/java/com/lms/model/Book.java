package com.lms.model;

import java.time.LocalDate;

/**
 * Book — domain model.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class Book {

    private int       bookId;
    private String    title;
    private int       authorId;
    private String    authorName;   // joined field for display
    private int       genreId;
    private String    genreName;    // joined field for display
    private String    isbn;
    private int       totalCopies;
    private int       availCopies;
    private String    status;       // Available | Borrowed | Reserved
    private LocalDate addedDate;

    // ── constructors ─────────────────────────────────────────
    public Book() {}

    public Book(int bookId, String title, int authorId, String authorName,
                int genreId, String genreName, String isbn,
                int totalCopies, int availCopies, String status, LocalDate addedDate) {
        this.bookId      = bookId;
        this.title       = title;
        this.authorId    = authorId;
        this.authorName  = authorName;
        this.genreId     = genreId;
        this.genreName   = genreName;
        this.isbn        = isbn;
        this.totalCopies = totalCopies;
        this.availCopies = availCopies;
        this.status      = status;
        this.addedDate   = addedDate;
    }

    // ── getters / setters ─────────────────────────────────────
    public int       getBookId()      { return bookId; }
    public void      setBookId(int v) { this.bookId = v; }

    public String    getTitle()       { return title; }
    public void      setTitle(String v) { this.title = v; }

    public int       getAuthorId()    { return authorId; }
    public void      setAuthorId(int v) { this.authorId = v; }

    public String    getAuthorName()  { return authorName; }
    public void      setAuthorName(String v) { this.authorName = v; }

    public int       getGenreId()     { return genreId; }
    public void      setGenreId(int v) { this.genreId = v; }

    public String    getGenreName()   { return genreName; }
    public void      setGenreName(String v) { this.genreName = v; }

    public String    getIsbn()        { return isbn; }
    public void      setIsbn(String v) { this.isbn = v; }

    public int       getTotalCopies() { return totalCopies; }
    public void      setTotalCopies(int v) { this.totalCopies = v; }

    public int       getAvailCopies() { return availCopies; }
    public void      setAvailCopies(int v) { this.availCopies = v; }

    public String    getStatus()      { return status; }
    public void      setStatus(String v) { this.status = v; }

    public LocalDate getAddedDate()   { return addedDate; }
    public void      setAddedDate(LocalDate v) { this.addedDate = v; }

    public boolean   isAvailable()    { return availCopies > 0; }

    @Override
    public String toString() {
        return String.format("[BK%03d] %s — %s (%s)", bookId, title, authorName, status);
    }
}
