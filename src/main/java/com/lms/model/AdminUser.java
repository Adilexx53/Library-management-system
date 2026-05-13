package com.lms.model;

import java.time.LocalDateTime;

/**
 * AdminUser — librarian / admin account.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class AdminUser {

    private int           adminId;
    private String        username;
    private String        passwordHash;
    private String        salt;
    private String        fullName;
    private String        role;      // ADMIN | LIBRARIAN
    private boolean       active;
    private LocalDateTime lastLogin;

    public AdminUser() {}

    // ── getters / setters ─────────────────────────────────────
    public int           getAdminId()          { return adminId; }
    public void          setAdminId(int v)     { this.adminId = v; }

    public String        getUsername()         { return username; }
    public void          setUsername(String v) { this.username = v; }

    public String        getPasswordHash()     { return passwordHash; }
    public void          setPasswordHash(String v) { this.passwordHash = v; }

    public String        getSalt()             { return salt; }
    public void          setSalt(String v)     { this.salt = v; }

    public String        getFullName()         { return fullName; }
    public void          setFullName(String v) { this.fullName = v; }

    public String        getRole()             { return role; }
    public void          setRole(String v)     { this.role = v; }

    public boolean       isActive()            { return active; }
    public void          setActive(boolean v)  { this.active = v; }

    public LocalDateTime getLastLogin()        { return lastLogin; }
    public void          setLastLogin(LocalDateTime v) { this.lastLogin = v; }
}
