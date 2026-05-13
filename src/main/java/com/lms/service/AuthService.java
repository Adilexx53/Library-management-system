package com.lms.service;

import com.lms.dao.AdminUserDAO;
import com.lms.dao.AuditDAO;
import com.lms.dao.MemberDAO;
import com.lms.model.AdminUser;
import com.lms.model.Member;
import com.lms.security.PasswordUtil;
import com.lms.security.SessionManager;

/**
 * AuthService — authentication and registration logic.
 *
 * Rules:
 *  - Admin login uses the admin_users table
 *  - Member login uses the members table
 *  - All passwords verified with salted SHA-256
 *  - Failed logins are audited
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class AuthService {

    private final AdminUserDAO adminDAO  = new AdminUserDAO();
    private final MemberDAO    memberDAO = new MemberDAO();
    private final AuditDAO     audit     = new AuditDAO();

    public enum LoginResult {
        SUCCESS_ADMIN,
        SUCCESS_MEMBER,
        INVALID_CREDENTIALS,
        ACCOUNT_INACTIVE,
        ERROR
    }

    // ── ADMIN LOGIN ──────────────────────────────────────────
    /**
     * Authenticate an admin/librarian by username + password.
     * Populates SessionManager on success.
     */
    public LoginResult loginAdmin(String username, String plainPassword) {
        try {
            AdminUser admin = adminDAO.findByUsername(username.trim());
            if (admin == null) {
                audit.log("ADMIN_LOGIN_FAIL", username, "Username not found");
                return LoginResult.INVALID_CREDENTIALS;
            }
            if (!admin.isActive()) {
                audit.log("ADMIN_LOGIN_FAIL", username, "Account inactive");
                return LoginResult.ACCOUNT_INACTIVE;
            }
            if (!PasswordUtil.verify(plainPassword, admin.getPasswordHash(), admin.getSalt())) {
                audit.log("ADMIN_LOGIN_FAIL", username, "Wrong password");
                return LoginResult.INVALID_CREDENTIALS;
            }
            // Success
            SessionManager.getInstance().loginAsAdmin(admin);
            adminDAO.updateLastLogin(admin.getAdminId());
            audit.log("ADMIN_LOGIN_OK", username, "Role: " + admin.getRole());
            return LoginResult.SUCCESS_ADMIN;

        } catch (Exception e) {
            return LoginResult.ERROR;
        }
    }

    // ── MEMBER LOGIN ─────────────────────────────────────────
    public LoginResult loginMember(String email, String plainPassword) {
        try {
            Member member = memberDAO.findByEmail(email.trim());
            if (member == null) {
                audit.log("MEMBER_LOGIN_FAIL", email, "Email not found");
                return LoginResult.INVALID_CREDENTIALS;
            }
            if (!member.isActive()) {
                return LoginResult.ACCOUNT_INACTIVE;
            }
            if (!PasswordUtil.verify(plainPassword, member.getPasswordHash(), member.getSalt())) {
                audit.log("MEMBER_LOGIN_FAIL", email, "Wrong password");
                return LoginResult.INVALID_CREDENTIALS;
            }
            SessionManager.getInstance().loginAsMember(member);
            audit.log("MEMBER_LOGIN_OK", email, "Member ID: " + member.getMemberId());
            return LoginResult.SUCCESS_MEMBER;

        } catch (Exception e) {
            return LoginResult.ERROR;
        }
    }

    // ── REGISTER MEMBER ──────────────────────────────────────
    public static class RegistrationResult {
        public final boolean success;
        public final String  message;
        public final Member  member;
        RegistrationResult(boolean s, String m, Member mb) { success=s; message=m; member=mb; }
    }

    public RegistrationResult registerMember(String fullName, String email, String phone,
                                              String nationalId, String memberType,
                                              String plainPassword) {
        // Validation
        if (fullName == null || fullName.trim().isEmpty())
            return new RegistrationResult(false, "Full name is required.", null);
        if (email == null || !email.contains("@"))
            return new RegistrationResult(false, "Valid email is required.", null);
        if (nationalId == null || nationalId.trim().isEmpty())
            return new RegistrationResult(false, "National/Student ID is required.", null);
        if (plainPassword == null || plainPassword.length() < 6)
            return new RegistrationResult(false, "Password must be at least 6 characters.", null);

        // Check email uniqueness
        if (memberDAO.findByEmail(email.trim()) != null)
            return new RegistrationResult(false, "An account with this email already exists.", null);

        // Hash password
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(plainPassword, salt);

        Member m = new Member();
        m.setFullName   (fullName.trim());
        m.setEmail      (email.trim());
        m.setPhone      (phone);
        m.setNationalId (nationalId.trim());
        m.setMemberType (memberType);
        m.setPasswordHash(hash);
        m.setSalt       (salt);
        m.setActive     (true);

        boolean ok = memberDAO.insert(m);
        if (ok) {
            audit.log("MEMBER_REGISTERED", email, "Name: " + fullName);
            return new RegistrationResult(true,
                "Registration successful! Your Member ID is: " + m.getMemberCode(), m);
        }
        return new RegistrationResult(false, "Registration failed. Please try again.", null);
    }

    // ── LOGOUT ───────────────────────────────────────────────
    public void logout() {
        String name = SessionManager.getInstance().getDisplayName();
        audit.log("LOGOUT", name, "Session ended");
        SessionManager.getInstance().logout();
    }

    // ── CHANGE PASSWORD ──────────────────────────────────────
    public boolean changeAdminPassword(int adminId, String currentPlain,
                                       String newPlain, AdminUser admin) {
        if (!PasswordUtil.verify(currentPlain, admin.getPasswordHash(), admin.getSalt()))
            return false;
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(newPlain, salt);
        return adminDAO.updatePassword(adminId, hash, salt);
    }
}
