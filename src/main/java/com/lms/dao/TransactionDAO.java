package com.lms.dao;

import com.lms.model.Transaction;
import com.lms.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TransactionDAO {
    private static final Logger LOG = Logger.getLogger(TransactionDAO.class.getName());
    private static final String SELECT_BASE =
        "SELECT t.*, b.title AS book_title, m.full_name AS member_name, " +
        "       CONCAT('MB', LPAD(m.member_id,3,'0')) AS member_code " +
        "FROM transactions t " +
        "JOIN books   b ON t.book_id   = b.book_id " +
        "JOIN members m ON t.member_id = m.member_id ";

    public List<Transaction> findAll() { return query(SELECT_BASE + "ORDER BY t.borrow_date DESC", ps -> {}); }
    public List<Transaction> findActive() { return query(SELECT_BASE + "WHERE t.status IN ('Active','Overdue') ORDER BY t.due_date", ps -> {}); }
    public List<Transaction> findByMember(int id) { return query(SELECT_BASE + "WHERE t.member_id=? ORDER BY t.borrow_date DESC", ps -> ps.setInt(1,id)); }
    public List<Transaction> findByBook(int id)   { return query(SELECT_BASE + "WHERE t.book_id=? ORDER BY t.borrow_date DESC",   ps -> ps.setInt(1,id)); }

    public int countActiveBorrows(int memberId) {
        try (PreparedStatement ps = db().prepareStatement("SELECT COUNT(*) FROM transactions WHERE member_id=? AND status IN ('Active','Overdue')")) {
            ps.setInt(1,memberId);
            try (ResultSet rs=ps.executeQuery()) { if(rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { LOG.log(Level.SEVERE,"countActiveBorrows",e); }
        return 0;
    }

    public boolean insert(Transaction txn) {
        String sql="INSERT INTO transactions(book_id,member_id,borrow_date,due_date,processed_by,status) VALUES(?,?,?,?,?,'Active')";
        try (PreparedStatement ps=db().prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,txn.getBookId()); ps.setInt(2,txn.getMemberId());
            ps.setDate(3,Date.valueOf(txn.getBorrowDate())); ps.setDate(4,Date.valueOf(txn.getDueDate()));
            if(txn.getProcessedBy()!=null) ps.setInt(5,txn.getProcessedBy()); else ps.setNull(5,Types.INTEGER);
            if(ps.executeUpdate()>0) { try(ResultSet k=ps.getGeneratedKeys()){if(k.next())txn.setTxnId(k.getInt(1));} return true; }
        } catch (SQLException e) { LOG.log(Level.SEVERE,"insert txn",e); }
        return false;
    }
    public boolean insertTransaction(Transaction t) { return insert(t); }

    public boolean markReturned(int txnId, LocalDate ret) {
        try (PreparedStatement ps=db().prepareStatement("UPDATE transactions SET return_date=?,status='Returned' WHERE txn_id=? AND status!='Returned'")) {
            ps.setDate(1,Date.valueOf(ret)); ps.setInt(2,txnId); return ps.executeUpdate()>0;
        } catch (SQLException e) { LOG.log(Level.SEVERE,"markReturned",e); return false; }
    }

    public int markOverdues() {
        try (Statement st=db().createStatement()) {
            return st.executeUpdate("UPDATE transactions SET status='Overdue' WHERE status='Active' AND due_date<CURRENT_DATE AND return_date IS NULL");
        } catch (SQLException e) { LOG.log(Level.SEVERE,"markOverdues",e); return 0; }
    }

    public int countOverdue() {
        try (Statement st=db().createStatement(); ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM transactions WHERE status='Overdue' OR(status='Active' AND due_date<CURRENT_DATE)")) {
            if(rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.log(Level.WARNING,"countOverdue",e); }
        return 0;
    }

    public int countActiveBorrowsTotal() {
        try (Statement st=db().createStatement(); ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM transactions WHERE status IN('Active','Overdue')")) {
            if(rs.next()) return rs.getInt(1);
        } catch (SQLException e) { LOG.log(Level.WARNING,"countActiveTotal",e); }
        return 0;
    }

    public Transaction findActiveTxn(int memberId, int bookId) {
        return queryOne(SELECT_BASE+"WHERE t.member_id=? AND t.book_id=? AND t.status IN('Active','Overdue')", ps->{ps.setInt(1,memberId);ps.setInt(2,bookId);});
    }

    @FunctionalInterface interface PS { void set(PreparedStatement p) throws SQLException; }
    private List<Transaction> query(String sql, PS s) {
        List<Transaction> l=new ArrayList<>();
        try(PreparedStatement ps=db().prepareStatement(sql)){s.set(ps);try(ResultSet rs=ps.executeQuery()){while(rs.next())l.add(map(rs));}}
        catch(SQLException e){LOG.log(Level.SEVERE,"query",e);}
        return l;
    }
    private Transaction queryOne(String sql, PS s) {
        try(PreparedStatement ps=db().prepareStatement(sql)){s.set(ps);try(ResultSet rs=ps.executeQuery()){if(rs.next())return map(rs);}}
        catch(SQLException e){LOG.log(Level.SEVERE,"queryOne",e);}
        return null;
    }
    private Transaction map(ResultSet rs) throws SQLException {
        Transaction t=new Transaction();
        t.setTxnId(rs.getInt("txn_id")); t.setBookId(rs.getInt("book_id")); t.setBookTitle(rs.getString("book_title"));
        t.setMemberId(rs.getInt("member_id")); t.setMemberName(rs.getString("member_name")); t.setMemberCode(rs.getString("member_code"));
        t.setStatus(rs.getString("status"));
        Date bd=rs.getDate("borrow_date"); if(bd!=null)t.setBorrowDate(bd.toLocalDate());
        Date dd=rs.getDate("due_date");    if(dd!=null)t.setDueDate(dd.toLocalDate());
        Date rd=rs.getDate("return_date"); if(rd!=null)t.setReturnDate(rd.toLocalDate());
        int pb=rs.getInt("processed_by"); if(!rs.wasNull())t.setProcessedBy(pb);
        return t;
    }
    private Connection db() { return DatabaseManager.getInstance().getConnection(); }
}
