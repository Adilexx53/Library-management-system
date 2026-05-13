package com.lms.service;

import com.lms.dao.AuditDAO;
import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Book;
import com.lms.model.Member;
import com.lms.model.Transaction;
import com.lms.security.SessionManager;
import com.lms.util.DatabaseManager;

import java.time.LocalDate;
import java.util.List;

/**
 * TransactionService — borrow / return business logic.
 *
 * Business Rules enforced here:
 *  1. A member may borrow at most MAX_BORROWS books simultaneously.
 *  2. A book can only be borrowed if avail_copies > 0.
 *  3. Due date = borrow_date + LOAN_DAYS.
 *  4. A member must be active.
 *  5. Return is rejected if no active transaction exists for member+book.
 *  6. Overdue status is refreshed on every service call.
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class TransactionService {

    public static final int MAX_BORROWS = 3;
    public static final int LOAN_DAYS   = 14;

    private final TransactionDAO txnDAO    = new TransactionDAO();
    private final BookDAO        bookDAO   = new BookDAO();
    private final MemberDAO      memberDAO = new MemberDAO();
    private final AuditDAO       audit     = new AuditDAO();

    // ── Result wrapper ────────────────────────────────────────
    public static class TxnResult {
        public final boolean     success;
        public final String      message;
        public final Transaction transaction;

        TxnResult(boolean s, String m, Transaction t) { success=s; message=m; transaction=t; }
        public static TxnResult fail(String msg)       { return new TxnResult(false, msg, null); }
        public static TxnResult ok(String msg, Transaction t) { return new TxnResult(true, msg, t); }
    }

    // ── BORROW ───────────────────────────────────────────────
    /**
     * Process a borrow request.
     *
     * @param memberId  DB primary key of the member
     * @param bookId    DB primary key of the book
     * @return TxnResult with outcome details
     */
    public TxnResult borrowBook(int memberId, int bookId) {
        // Refresh overdue statuses first
        txnDAO.markOverdues();

        Member member = memberDAO.findById(memberId);
        if (member == null)
            return TxnResult.fail("Member not found.");
        if (!member.isActive())
            return TxnResult.fail("Member account is inactive. Contact the librarian.");

        Book book = bookDAO.findById(bookId);
        if (book == null)
            return TxnResult.fail("Book not found.");
        if (book.getAvailCopies() < 1)
            return TxnResult.fail("No available copies of \"" + book.getTitle() + "\".");

        int activeBorrows = txnDAO.countActiveBorrows(memberId);
        if (activeBorrows >= MAX_BORROWS)
            return TxnResult.fail(member.getFullName() + " already has " + activeBorrows +
                " book(s) borrowed (limit is " + MAX_BORROWS + ").");

        // All checks passed — use a transaction (DB transaction)
        try {
            DatabaseManager.getInstance().beginTransaction();

            Transaction txn = new Transaction(
                bookId, memberId,
                LocalDate.now(),
                LocalDate.now().plusDays(LOAN_DAYS),
                currentAdminId()
            );

            boolean txnOk  = txnDAO.insertTransaction(txn);
            boolean bookOk = bookDAO.decrementAvail(bookId);

            if (!txnOk || !bookOk) {
                DatabaseManager.getInstance().rollback();
                return TxnResult.fail("Failed to process borrow. Please try again.");
            }

            DatabaseManager.getInstance().commit();
            audit.log("BORROW",
                SessionManager.getInstance().getDisplayName(),
                "Member=" + member.getMemberCode() + " Book=[" + bookId + "] " + book.getTitle());

            String msg = String.format(
                "✔  \"%s\" borrowed by %s.\n   Due date: %s",
                book.getTitle(), member.getFullName(), txn.getDueDate());
            return TxnResult.ok(msg, txn);

        } catch (Exception e) {
            DatabaseManager.getInstance().rollback();
            return TxnResult.fail("Unexpected error: " + e.getMessage());
        }
    }

    // ── RETURN ───────────────────────────────────────────────
    public TxnResult returnBook(int memberId, int bookId) {
        txnDAO.markOverdues();

        Member member = memberDAO.findById(memberId);
        if (member == null) return TxnResult.fail("Member not found.");

        Book book = bookDAO.findById(bookId);
        if (book == null) return TxnResult.fail("Book not found.");

        Transaction active = txnDAO.findActiveTxn(memberId, bookId);
        if (active == null)
            return TxnResult.fail("No active borrow record found for " +
                member.getFullName() + " with \"" + book.getTitle() + "\".");

        try {
            DatabaseManager.getInstance().beginTransaction();

            boolean txnOk  = txnDAO.markReturned(active.getTxnId(), LocalDate.now());
            boolean bookOk = bookDAO.incrementAvail(bookId);

            if (!txnOk || !bookOk) {
                DatabaseManager.getInstance().rollback();
                return TxnResult.fail("Failed to process return. Please try again.");
            }

            DatabaseManager.getInstance().commit();
            audit.log("RETURN",
                SessionManager.getInstance().getDisplayName(),
                "Member=" + member.getMemberCode() + " Book=[" + bookId + "] " + book.getTitle());

            boolean wasOverdue = active.isOverdue();
            String msg = String.format(
                "✔  \"%s\" returned by %s.%s",
                book.getTitle(), member.getFullName(),
                wasOverdue ? "\n   ⚠ This book was OVERDUE by " + active.daysOverdue() + " day(s)." : "");
            return TxnResult.ok(msg, active);

        } catch (Exception e) {
            DatabaseManager.getInstance().rollback();
            return TxnResult.fail("Unexpected error: " + e.getMessage());
        }
    }

    // ── REFRESH OVERDUES ─────────────────────────────────────
    public int refreshOverdues() {
        return txnDAO.markOverdues();
    }

    // ── QUERIES (delegated) ───────────────────────────────────
    public List<Transaction> getAllTransactions()             { return txnDAO.findAll(); }
    public List<Transaction> getActiveTransactions()         { return txnDAO.findActive(); }
    public List<Transaction> getMemberTransactions(int id)   { return txnDAO.findByMember(id); }
    public int               countBorrowed()                 { return txnDAO.countActiveBorrowsTotal(); }
    public int               countOverdue()                  { return txnDAO.countOverdue(); }

    // ── helper ────────────────────────────────────────────────
    private Integer currentAdminId() {
        SessionManager sm = SessionManager.getInstance();
        return sm.isLibrarian() ? sm.getCurrentAdmin().getAdminId() : null;
    }
}
