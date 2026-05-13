package com.lms.dao;

import com.lms.model.AdminUser;
import com.lms.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AdminUserDAO — JDBC data access for admin_users.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class AdminUserDAO {

    private static final Logger LOG = Logger.getLogger(AdminUserDAO.class.getName());

    // ── FIND BY USERNAME ─────────────────────────────────────
    public AdminUser findByUsername(String username) {
        String sql = "SELECT * FROM admin_users WHERE username = ? AND is_active = 1";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByUsername admin failed", e);
        }
        return null;
    }

    // ── UPDATE LAST LOGIN ────────────────────────────────────
    public void updateLastLogin(int adminId) {
        String sql = "UPDATE admin_users SET last_login = NOW() WHERE admin_id = ?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "updateLastLogin failed", e);
        }
    }

    // ── UPDATE PASSWORD ──────────────────────────────────────
    public boolean updatePassword(int adminId, String hash, String salt) {
        String sql = "UPDATE admin_users SET password_hash=?, salt=? WHERE admin_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setInt   (3, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updatePassword admin failed", e);
        }
        return false;
    }

    // ── MAPPER ───────────────────────────────────────────────
    private AdminUser map(ResultSet rs) throws SQLException {
        AdminUser a = new AdminUser();
        a.setAdminId     (rs.getInt   ("admin_id"));
        a.setUsername    (rs.getString("username"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setSalt        (rs.getString("salt"));
        a.setFullName    (rs.getString("full_name"));
        a.setRole        (rs.getString("role"));
        a.setActive      (rs.getInt   ("is_active") == 1);
        Timestamp ts = rs.getTimestamp("last_login");
        if (ts != null) a.setLastLogin(ts.toLocalDateTime());
        return a;
    }

    private Connection db() { return DatabaseManager.getInstance().getConnection(); }
}
