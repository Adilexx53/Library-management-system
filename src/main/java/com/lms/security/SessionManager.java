package com.lms.security;

import com.lms.model.AdminUser;
import com.lms.model.Member;

/**
 * SessionManager — singleton that holds the authenticated user.
 * Supports two principal types: AdminUser (ADMIN/LIBRARIAN) and Member.
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class SessionManager {

    public enum Role { ADMIN, LIBRARIAN, MEMBER, NONE }

    private static SessionManager instance;

    private AdminUser currentAdmin;
    private Member    currentMember;
    private Role      currentRole = Role.NONE;
    private long      loginTime;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    // ── login ────────────────────────────────────────────────
    public void loginAsAdmin(AdminUser admin) {
        this.currentAdmin  = admin;
        this.currentMember = null;
        this.currentRole   = admin.getRole().equals("ADMIN") ? Role.ADMIN : Role.LIBRARIAN;
        this.loginTime     = System.currentTimeMillis();
    }

    public void loginAsMember(Member member) {
        this.currentMember = member;
        this.currentAdmin  = null;
        this.currentRole   = Role.MEMBER;
        this.loginTime     = System.currentTimeMillis();
    }

    // ── logout ───────────────────────────────────────────────
    public void logout() {
        currentAdmin  = null;
        currentMember = null;
        currentRole   = Role.NONE;
        loginTime     = 0;
    }

    // ── checks ───────────────────────────────────────────────
    public boolean isLoggedIn()    { return currentRole != Role.NONE; }
    public boolean isAdmin()       { return currentRole == Role.ADMIN; }
    public boolean isLibrarian()   { return currentRole == Role.LIBRARIAN || currentRole == Role.ADMIN; }
    public boolean isMember()      { return currentRole == Role.MEMBER; }

    /** Can the current user manage books / members? */
    public boolean canManageBooks()    { return isLibrarian(); }
    public boolean canManageMembers()  { return isLibrarian(); }
    public boolean canViewReports()    { return isLibrarian(); }
    public boolean canManageAdmins()   { return isAdmin(); }

    // ── getters ──────────────────────────────────────────────
    public Role      getCurrentRole()   { return currentRole; }
    public AdminUser getCurrentAdmin()  { return currentAdmin; }
    public Member    getCurrentMember() { return currentMember; }

    public String getDisplayName() {
        if (currentAdmin  != null) return currentAdmin.getFullName();
        if (currentMember != null) return currentMember.getFullName();
        return "Guest";
    }

    public String getRoleLabel() {
        return switch (currentRole) {
            case ADMIN     -> "Administrator";
            case LIBRARIAN -> "Librarian";
            case MEMBER    -> "Member";
            default        -> "—";
        };
    }

    /** Returns admin_id or member_id depending on who is logged in. */
    public int getCurrentUserId() {
        if (currentAdmin  != null) return currentAdmin.getAdminId();
        if (currentMember != null) return currentMember.getMemberId();
        return -1;
    }

    public long getLoginTime() { return loginTime; }
}
