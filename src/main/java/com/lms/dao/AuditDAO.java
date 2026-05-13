package com.lms.dao;

import com.lms.util.DatabaseManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AuditDAO — writes entries to the audit_log table.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class AuditDAO {
    private static final Logger LOG = Logger.getLogger(AuditDAO.class.getName());

    public void log(String action, String performedBy, String details) {
        String sql = "INSERT INTO audit_log (action, performed_by, details) VALUES (?,?,?)";
        try (PreparedStatement ps =
                 DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, action);
            ps.setString(2, performedBy);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "audit log insert failed", e);
        }
    }
}
