package com.lms.dao;

import com.lms.model.Reservation;
import com.lms.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ReservationDAO — JDBC data access for book reservations.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ReservationDAO {

    private static final Logger LOG = Logger.getLogger(ReservationDAO.class.getName());

    private static final String SELECT_BASE =
        "SELECT r.*, b.title AS book_title, m.full_name AS member_name, " +
        "CONCAT('MB',LPAD(m.member_id,3,'0')) AS member_code " +
        "FROM reservations r " +
        "JOIN books b ON r.book_id=b.book_id " +
        "JOIN members m ON r.member_id=m.member_id ";

    public boolean insert(Reservation r) {
        String sql = "INSERT INTO reservations(book_id,member_id,expiry_date,status,notes) VALUES(?,?,?,'Pending',?)";
        try (PreparedStatement ps = db().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getBookId());
            ps.setInt(2, r.getMemberId());
            ps.setDate(3, Date.valueOf(r.getExpiryDate()));
            ps.setString(4, r.getNotes() != null ? r.getNotes() : "");
            if (ps.executeUpdate() > 0) {
                try (ResultSet k = ps.getGeneratedKeys()) { if (k.next()) r.setReservationId(k.getInt(1)); }
                return true;
            }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "insert reservation", e); }
        return false;
    }

    public List<Reservation> findAll() {
        return query(SELECT_BASE + "ORDER BY r.reserved_date DESC", ps -> {});
    }

    public List<Reservation> findPending() {
        return query(SELECT_BASE + "WHERE r.status='Pending' ORDER BY r.reserved_date", ps -> {});
    }

    public List<Reservation> findByMember(int memberId) {
        return query(SELECT_BASE + "WHERE r.member_id=? ORDER BY r.reserved_date DESC",
            ps -> ps.setInt(1, memberId));
    }

    public boolean updateStatus(int resId, String status, int adminId) {
        String sql = "UPDATE reservations SET status=?, processed_by=? WHERE reservation_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, adminId); ps.setInt(3, resId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { LOG.log(Level.SEVERE, "updateStatus reservation", e); return false; }
    }

    public int countPending() {
        try (Statement st = db().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM reservations WHERE status='Pending'")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.log(Level.WARNING, "countPending", e); }
        return 0;
    }

    @FunctionalInterface interface PS { void set(PreparedStatement p) throws SQLException; }

    private List<Reservation> query(String sql, PS setter) {
        List<Reservation> list = new ArrayList<>();
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { LOG.log(Level.SEVERE, "query reservations", e); }
        return list;
    }

    private Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setReservationId(rs.getInt("reservation_id"));
        r.setBookId(rs.getInt("book_id"));
        r.setBookTitle(rs.getString("book_title"));
        r.setMemberId(rs.getInt("member_id"));
        r.setMemberName(rs.getString("member_name"));
        r.setMemberCode(rs.getString("member_code"));
        r.setStatus(rs.getString("status"));
        r.setNotes(rs.getString("notes"));
        Date ed = rs.getDate("expiry_date"); if (ed!=null) r.setExpiryDate(ed.toLocalDate());
        Timestamp rd = rs.getTimestamp("reserved_date"); if (rd!=null) r.setReservedDate(rd.toLocalDateTime());
        int pb = rs.getInt("processed_by"); if (!rs.wasNull()) r.setProcessedBy(pb);
        return r;
    }

    private Connection db() { return DatabaseManager.getInstance().getConnection(); }
}
