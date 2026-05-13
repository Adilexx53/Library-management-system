package com.lms.dao;

import com.lms.model.Reservation;
import com.lms.model.Ticket;
import com.lms.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * TicketDAO — JDBC data access for support tickets.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class TicketDAO {

    private static final Logger LOG = Logger.getLogger(TicketDAO.class.getName());

    public boolean insert(Ticket t) {
        String sql = "INSERT INTO tickets(full_name,email,member_id,topic,message,status) VALUES(?,?,?,?,?,'Open')";
        try (PreparedStatement ps = db().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getFullName());
            ps.setString(2, t.getEmail());
            if (t.getMemberId() != null) ps.setInt(3, t.getMemberId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, t.getTopic());
            ps.setString(5, t.getMessage());
            if (ps.executeUpdate() > 0) {
                try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) t.setTicketId(k.getInt(1)); }
                return true;
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "insert ticket", e); }
        return false;
    }

    public List<Ticket> findAll() {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT * FROM tickets ORDER BY created_at DESC";
        try (Statement st = db().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { LOG.log(Level.SEVERE, "findAll tickets", e); }
        return list;
    }

    public List<Ticket> findByStatus(String status) {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE status=? ORDER BY created_at DESC";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "findByStatus tickets", e); }
        return list;
    }

    public List<Ticket> findByMember(int memberId) {
        List<Ticket> list = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE member_id=? ORDER BY created_at DESC";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "findByMember tickets", e); }
        return list;
    }

    public boolean updateStatus(int ticketId, String status, String response, int adminId) {
        String sql = "UPDATE tickets SET status=?, admin_response=?, resolved_by=?, updated_at=NOW() WHERE ticket_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, response);
            ps.setInt(3, adminId);
            ps.setInt(4, ticketId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "updateStatus ticket", e); return false; }
    }

    public int countOpen() {
        try (Statement st = db().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM tickets WHERE status IN ('Open','In Progress')")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.log(Level.WARNING, "countOpen tickets", e); }
        return 0;
    }

    private Ticket map(ResultSet rs) throws SQLException {
        Ticket t = new Ticket();
        t.setTicketId(rs.getInt("ticket_id"));
        t.setFullName(rs.getString("full_name"));
        t.setEmail(rs.getString("email"));
        int mid = rs.getInt("member_id"); if (!rs.wasNull()) t.setMemberId(mid);
        t.setTopic(rs.getString("topic"));
        t.setMessage(rs.getString("message"));
        t.setStatus(rs.getString("status"));
        t.setAdminResponse(rs.getString("admin_response"));
        Timestamp ca = rs.getTimestamp("created_at"); if (ca!=null) t.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at"); if (ua!=null) t.setUpdatedAt(ua.toLocalDateTime());
        int rb = rs.getInt("resolved_by"); if (!rs.wasNull()) t.setResolvedBy(rb);
        return t;
    }

    private Connection db() { return DatabaseManager.getInstance().getConnection(); }
}


