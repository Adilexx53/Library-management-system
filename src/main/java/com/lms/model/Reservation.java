package com.lms.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Reservation — book reservation by a member.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class Reservation {
    private int           reservationId;
    private int           bookId;
    private String        bookTitle;     // joined
    private int           memberId;
    private String        memberName;    // joined
    private String        memberCode;    // joined
    private LocalDateTime reservedDate;
    private LocalDate     expiryDate;
    private String        status;        // Pending | Approved | Cancelled | Fulfilled
    private String        notes;
    private Integer       processedBy;

    public Reservation() {}

    public String getReservationCode() { return String.format("RES%04d", reservationId); }

    // Getters / Setters
    public int           getReservationId()         { return reservationId; }
    public void          setReservationId(int v)     { this.reservationId = v; }
    public int           getBookId()                 { return bookId; }
    public void          setBookId(int v)            { this.bookId = v; }
    public String        getBookTitle()              { return bookTitle; }
    public void          setBookTitle(String v)      { this.bookTitle = v; }
    public int           getMemberId()               { return memberId; }
    public void          setMemberId(int v)          { this.memberId = v; }
    public String        getMemberName()             { return memberName; }
    public void          setMemberName(String v)     { this.memberName = v; }
    public String        getMemberCode()             { return memberCode; }
    public void          setMemberCode(String v)     { this.memberCode = v; }
    public LocalDateTime getReservedDate()           { return reservedDate; }
    public void          setReservedDate(LocalDateTime v) { this.reservedDate = v; }
    public LocalDate     getExpiryDate()             { return expiryDate; }
    public void          setExpiryDate(LocalDate v)  { this.expiryDate = v; }
    public String        getStatus()                 { return status; }
    public void          setStatus(String v)         { this.status = v; }
    public String        getNotes()                  { return notes; }
    public void          setNotes(String v)          { this.notes = v; }
    public Integer       getProcessedBy()            { return processedBy; }
    public void          setProcessedBy(Integer v)   { this.processedBy = v; }
}
