package com.lms.model;

import java.time.LocalDateTime;

/**
 * Ticket — support ticket submitted by member or guest.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class Ticket {
    private int           ticketId;
    private String        fullName;
    private String        email;
    private Integer       memberId;
    private String        topic;
    private String        message;
    private String        status;       // Open | In Progress | Resolved | Closed
    private String        adminResponse;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer       resolvedBy;

    public Ticket() {}

    public String getTicketCode() { return String.format("TKT%04d", ticketId); }

    // Getters / Setters
    public int           getTicketId()          { return ticketId; }
    public void          setTicketId(int v)      { this.ticketId = v; }
    public String        getFullName()           { return fullName; }
    public void          setFullName(String v)   { this.fullName = v; }
    public String        getEmail()              { return email; }
    public void          setEmail(String v)      { this.email = v; }
    public Integer       getMemberId()           { return memberId; }
    public void          setMemberId(Integer v)  { this.memberId = v; }
    public String        getTopic()              { return topic; }
    public void          setTopic(String v)      { this.topic = v; }
    public String        getMessage()            { return message; }
    public void          setMessage(String v)    { this.message = v; }
    public String        getStatus()             { return status; }
    public void          setStatus(String v)     { this.status = v; }
    public String        getAdminResponse()      { return adminResponse; }
    public void          setAdminResponse(String v) { this.adminResponse = v; }
    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void          setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public LocalDateTime getUpdatedAt()          { return updatedAt; }
    public void          setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }
    public Integer       getResolvedBy()         { return resolvedBy; }
    public void          setResolvedBy(Integer v){ this.resolvedBy = v; }
}
