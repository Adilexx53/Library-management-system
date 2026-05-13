package com.lms.model;

import java.time.LocalDate;

/**
 * Transaction — borrow/return record.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class Transaction {

    private int       txnId;
    private int       bookId;
    private String    bookTitle;    // joined
    private int       memberId;
    private String    memberName;   // joined
    private String    memberCode;   // joined (MB001…)
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;   // null = not yet returned
    private Integer   processedBy;  // admin_id, nullable
    private String    status;       // Active | Returned | Overdue

    // ── constructors ─────────────────────────────────────────
    public Transaction() {}

    public Transaction(int bookId, int memberId, LocalDate borrowDate,
                       LocalDate dueDate, Integer processedBy) {
        this.bookId      = bookId;
        this.memberId    = memberId;
        this.borrowDate  = borrowDate;
        this.dueDate     = dueDate;
        this.processedBy = processedBy;
        this.status      = "Active";
    }

    // ── computed ─────────────────────────────────────────────
    public boolean isOverdue() {
        return returnDate == null && dueDate != null && LocalDate.now().isAfter(dueDate);
    }

    public long daysOverdue() {
        if (!isOverdue()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    public String getTxnCode() {
        return String.format("T%04d", txnId);
    }

    // ── getters / setters ─────────────────────────────────────
    public int       getTxnId()          { return txnId; }
    public void      setTxnId(int v)     { this.txnId = v; }

    public int       getBookId()         { return bookId; }
    public void      setBookId(int v)    { this.bookId = v; }

    public String    getBookTitle()      { return bookTitle; }
    public void      setBookTitle(String v) { this.bookTitle = v; }

    public int       getMemberId()       { return memberId; }
    public void      setMemberId(int v)  { this.memberId = v; }

    public String    getMemberName()     { return memberName; }
    public void      setMemberName(String v) { this.memberName = v; }

    public String    getMemberCode()     { return memberCode; }
    public void      setMemberCode(String v) { this.memberCode = v; }

    public LocalDate getBorrowDate()     { return borrowDate; }
    public void      setBorrowDate(LocalDate v) { this.borrowDate = v; }

    public LocalDate getDueDate()        { return dueDate; }
    public void      setDueDate(LocalDate v) { this.dueDate = v; }

    public LocalDate getReturnDate()     { return returnDate; }
    public void      setReturnDate(LocalDate v) { this.returnDate = v; }

    public Integer   getProcessedBy()    { return processedBy; }
    public void      setProcessedBy(Integer v) { this.processedBy = v; }

    public String    getStatus()         { return status; }
    public void      setStatus(String v) { this.status = v; }
}
