package com.lms.model;

import java.time.LocalDate;

/**
 * Member — library member domain model.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class Member {

    private int       memberId;
    private String    fullName;
    private String    email;
    private String    phone;
    private String    nationalId;
    private String    memberType;   // Student | Staff | Public
    private LocalDate joinDate;
    private String    passwordHash;
    private String    salt;
    private boolean   active;
    private int       activeBorrows; // computed — not in DB column

    // ── constructors ─────────────────────────────────────────
    public Member() {}

    public Member(int memberId, String fullName, String email, String phone,
                  String nationalId, String memberType, LocalDate joinDate, boolean active) {
        this.memberId   = memberId;
        this.fullName   = fullName;
        this.email      = email;
        this.phone      = phone;
        this.nationalId = nationalId;
        this.memberType = memberType;
        this.joinDate   = joinDate;
        this.active     = active;
    }

    // ── computed member ID string ─────────────────────────────
    public String getMemberCode() {
        return String.format("MB%03d", memberId);
    }

    // ── getters / setters ─────────────────────────────────────
    public int       getMemberId()         { return memberId; }
    public void      setMemberId(int v)    { this.memberId = v; }

    public String    getFullName()         { return fullName; }
    public void      setFullName(String v) { this.fullName = v; }

    public String    getEmail()            { return email; }
    public void      setEmail(String v)    { this.email = v; }

    public String    getPhone()            { return phone; }
    public void      setPhone(String v)    { this.phone = v; }

    public String    getNationalId()       { return nationalId; }
    public void      setNationalId(String v) { this.nationalId = v; }

    public String    getMemberType()       { return memberType; }
    public void      setMemberType(String v) { this.memberType = v; }

    public LocalDate getJoinDate()         { return joinDate; }
    public void      setJoinDate(LocalDate v) { this.joinDate = v; }

    public String    getPasswordHash()     { return passwordHash; }
    public void      setPasswordHash(String v) { this.passwordHash = v; }

    public String    getSalt()             { return salt; }
    public void      setSalt(String v)     { this.salt = v; }

    public boolean   isActive()            { return active; }
    public void      setActive(boolean v)  { this.active = v; }

    public int       getActiveBorrows()    { return activeBorrows; }
    public void      setActiveBorrows(int v) { this.activeBorrows = v; }

    @Override
    public String toString() {
        return String.format("%s — %s (%s)", getMemberCode(), fullName, memberType);
    }
}
