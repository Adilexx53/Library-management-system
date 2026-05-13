package com.lms.dao;

import com.lms.model.Member;
import com.lms.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MemberDAO — JDBC data access for the members table.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class MemberDAO {

    private static final Logger LOG = Logger.getLogger(MemberDAO.class.getName());

    private static final String SELECT_BASE =
        "SELECT m.*, " +
        "  (SELECT COUNT(*) FROM transactions t " +
        "   WHERE t.member_id = m.member_id AND t.status IN ('Active','Overdue')) AS active_borrows " +
        "FROM members m ";

    // ── FIND ALL ─────────────────────────────────────────────
    public List<Member> findAll() {
        List<Member> list = new ArrayList<>();
        try (PreparedStatement ps = db().prepareStatement(SELECT_BASE + "ORDER BY m.full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findAll members failed", e);
        }
        return list;
    }

    // ── SEARCH ───────────────────────────────────────────────
    public List<Member> search(String keyword) {
        List<Member> list = new ArrayList<>();
        String sql = SELECT_BASE +
            "WHERE m.full_name LIKE ? OR m.email LIKE ? OR m.national_id LIKE ? " +
            "ORDER BY m.full_name";
        String kw = "%" + keyword + "%";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "search members failed", e);
        }
        return list;
    }

    // ── FIND BY ID ───────────────────────────────────────────
    public Member findById(int id) {
        try (PreparedStatement ps = db().prepareStatement(SELECT_BASE + "WHERE m.member_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findById member failed", e);
        }
        return null;
    }

    // ── FIND BY EMAIL ────────────────────────────────────────
    public Member findByEmail(String email) {
        try (PreparedStatement ps = db().prepareStatement(SELECT_BASE + "WHERE m.email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "findByEmail failed", e);
        }
        return null;
    }

    // ── INSERT ───────────────────────────────────────────────
    public boolean insert(Member m) {
        String sql = "INSERT INTO members (full_name,email,phone,national_id,member_type,join_date,password_hash,salt,is_active) " +
                     "VALUES (?,?,?,?,?,?,?,?,1)";
        try (PreparedStatement ps = db().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getNationalId());
            ps.setString(5, m.getMemberType());
            ps.setDate  (6, Date.valueOf(LocalDate.now()));
            ps.setString(7, m.getPasswordHash());
            ps.setString(8, m.getSalt());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) m.setMemberId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "insert member failed", e);
        }
        return false;
    }

    // ── UPDATE ───────────────────────────────────────────────
    public boolean update(Member m) {
        String sql = "UPDATE members SET full_name=?,email=?,phone=?,national_id=?,member_type=? WHERE member_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getNationalId());
            ps.setString(5, m.getMemberType());
            ps.setInt   (6, m.getMemberId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "update member failed", e);
        }
        return false;
    }

    // ── TOGGLE ACTIVE ─────────────────────────────────────────
    public boolean setActive(int memberId, boolean active) {
        String sql = "UPDATE members SET is_active=? WHERE member_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setInt(1, active ? 1 : 0);
            ps.setInt(2, memberId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "setActive member failed", e);
        }
        return false;
    }

    // ── UPDATE PASSWORD ───────────────────────────────────────
    public boolean updatePassword(int memberId, String hash, String salt) {
        String sql = "UPDATE members SET password_hash=?, salt=? WHERE member_id=?";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setInt   (3, memberId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "updatePassword failed", e);
        }
        return false;
    }

    // ── COUNTS ───────────────────────────────────────────────
    public int countTotal()  { return countWhere("1=1"); }
    public int countActive() { return countWhere("is_active=1"); }

    private int countWhere(String cond) {
        try (Statement st = db().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM members WHERE " + cond)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "count failed", e);
        }
        return 0;
    }

    // ── MAPPER ───────────────────────────────────────────────
    private Member map(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setMemberId   (rs.getInt    ("member_id"));
        m.setFullName   (rs.getString ("full_name"));
        m.setEmail      (rs.getString ("email"));
        m.setPhone      (rs.getString ("phone"));
        m.setNationalId (rs.getString ("national_id"));
        m.setMemberType (rs.getString ("member_type"));
        m.setPasswordHash(rs.getString("password_hash"));
        m.setSalt       (rs.getString ("salt"));
        m.setActive     (rs.getInt    ("is_active") == 1);
        Date d = rs.getDate("join_date");
        if (d != null) m.setJoinDate(d.toLocalDate());
        try { m.setActiveBorrows(rs.getInt("active_borrows")); } catch (SQLException ignored) {}
        return m;
    }

    private Connection db() { return DatabaseManager.getInstance().getConnection(); }
}
