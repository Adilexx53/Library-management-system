package com.lms.report;

import com.lms.dao.BookDAO;
import com.lms.dao.MemberDAO;
import com.lms.dao.TransactionDAO;
import com.lms.model.Book;
import com.lms.model.Member;
import com.lms.model.Transaction;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ReportService — generates CSV and plain-text reports.
 *
 * For a production build, replace the plain-text PDF section
 * with iText or Apache PDFBox calls.
 *
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class ReportService {

    private static final Logger LOG = Logger.getLogger(ReportService.class.getName());
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DT_FMT   = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private final BookDAO        bookDAO   = new BookDAO();
    private final MemberDAO      memberDAO = new MemberDAO();
    private final TransactionDAO txnDAO    = new TransactionDAO();

    // ── BOOKS CSV ────────────────────────────────────────────
    public String exportBooksCSV(String filePath) {
        List<Book> books = bookDAO.findAll();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Book ID,Title,Author,Genre,ISBN,Total Copies,Available,Status,Added Date");
            for (Book b : books) {
                pw.printf("BK%03d,\"%s\",\"%s\",%s,%s,%d,%d,%s,%s%n",
                    b.getBookId(), b.getTitle(), b.getAuthorName(),
                    b.getGenreName(), b.getIsbn(),
                    b.getTotalCopies(), b.getAvailCopies(),
                    b.getStatus(),
                    b.getAddedDate() != null ? b.getAddedDate().format(DATE_FMT) : "");
            }
            return "Books catalogue exported: " + books.size() + " records → " + filePath;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "exportBooksCSV failed", e);
            return "Export failed: " + e.getMessage();
        }
    }

    // ── MEMBERS CSV ──────────────────────────────────────────
    public String exportMembersCSV(String filePath) {
        List<Member> members = memberDAO.findAll();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Member ID,Full Name,Type,Email,Phone,National ID,Join Date,Active,Active Borrows");
            for (Member m : members) {
                pw.printf("%s,\"%s\",%s,%s,%s,%s,%s,%s,%d%n",
                    m.getMemberCode(), m.getFullName(), m.getMemberType(),
                    m.getEmail(), nvl(m.getPhone()), m.getNationalId(),
                    m.getJoinDate() != null ? m.getJoinDate().format(DATE_FMT) : "",
                    m.isActive() ? "Yes" : "No",
                    m.getActiveBorrows());
            }
            return "Members exported: " + members.size() + " records → " + filePath;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "exportMembersCSV failed", e);
            return "Export failed: " + e.getMessage();
        }
    }

    // ── TRANSACTIONS CSV ─────────────────────────────────────
    public String exportTransactionsCSV(String filePath) {
        List<Transaction> txns = txnDAO.findAll();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Txn ID,Member Code,Member Name,Book Title,Borrow Date,Due Date,Return Date,Status");
            for (Transaction t : txns) {
                pw.printf("%s,%s,\"%s\",\"%s\",%s,%s,%s,%s%n",
                    t.getTxnCode(), t.getMemberCode(), t.getMemberName(), t.getBookTitle(),
                    fmt(t.getBorrowDate()), fmt(t.getDueDate()), fmt(t.getReturnDate()),
                    t.getStatus());
            }
            return "Transactions exported: " + txns.size() + " records → " + filePath;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "exportTransactionsCSV failed", e);
            return "Export failed: " + e.getMessage();
        }
    }

    // ── OVERDUE REPORT (text) ────────────────────────────────
    public String generateOverdueReport(String filePath) {
        List<Transaction> all    = txnDAO.findActive();
        LocalDate         today  = LocalDate.now();
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("=" .repeat(70));
            pw.println("  LIBRARY MANAGEMENT SYSTEM — OVERDUE REPORT");
            pw.println("  Simpsons Rule  |  ECCI/ECSI 3205");
            pw.printf ("  Generated: %s%n", LocalDateTime.now().format(DT_FMT));
            pw.println("=".repeat(70));
            pw.println();

            int count = 0;
            for (Transaction t : all) {
                if (t.getDueDate() != null && today.isAfter(t.getDueDate()) && t.getReturnDate() == null) {
                    count++;
                    long days = java.time.temporal.ChronoUnit.DAYS.between(t.getDueDate(), today);
                    pw.printf("  [%s]  %s%n", t.getTxnCode(), t.getBookTitle());
                    pw.printf("        Member : %s (%s)%n", t.getMemberName(), t.getMemberCode());
                    pw.printf("        Due    : %s    Overdue by %d day(s)%n",
                        fmt(t.getDueDate()), days);
                    pw.println();
                }
            }
            if (count == 0) pw.println("  No overdue books at this time.");
            pw.println("=".repeat(70));
            pw.printf("  Total Overdue: %d%n", count);
            pw.println("=".repeat(70));
            return String.format("Overdue report: %d overdue item(s) → %s", count, filePath);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "generateOverdueReport failed", e);
            return "Report failed: " + e.getMessage();
        }
    }

    // ── SUMMARY REPORT ───────────────────────────────────────
    public String generateSummaryReport(String filePath) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("=".repeat(70));
            pw.println("  LIBRARY MANAGEMENT SYSTEM — SUMMARY REPORT");
            pw.println("  Simpsons Rule  |  ECCI/ECSI 3205");
            pw.printf ("  Generated: %s%n", LocalDateTime.now().format(DT_FMT));
            pw.println("=".repeat(70));
            pw.println();
            pw.printf("  Total Books       : %d%n", bookDAO.countTotal());
            pw.printf("  Available Books   : %d%n", bookDAO.countAvailable());
            pw.printf("  Borrowed Books    : %d%n", bookDAO.countBorrowed());
            pw.printf("  Total Members     : %d%n", memberDAO.countTotal());
            pw.printf("  Active Members    : %d%n", memberDAO.countActive());
            pw.printf("  Active Borrows    : %d%n", txnDAO.countActiveBorrowsTotal());
            pw.printf("  Overdue Items     : %d%n", txnDAO.countOverdue());
            pw.println();
            pw.println("=".repeat(70));
            return "Summary report generated → " + filePath;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "generateSummaryReport failed", e);
            return "Report failed: " + e.getMessage();
        }
    }

    // ── helpers ───────────────────────────────────────────────
    private String fmt(LocalDate d)  { return d != null ? d.format(DATE_FMT) : "—"; }
    private String nvl(String s)     { return s != null ? s : ""; }
}
