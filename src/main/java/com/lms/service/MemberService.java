package com.lms.service;

import com.lms.dao.AuditDAO;
import com.lms.dao.MemberDAO;
import com.lms.model.Member;
import com.lms.security.PasswordUtil;
import com.lms.security.SessionManager;

import java.util.List;

/**
 * MemberService — business logic for member management.
 * Group: Simpsons Rule | ECCI/ECSI 3205
 */
public class MemberService {

    private final MemberDAO memberDAO = new MemberDAO();
    private final AuditDAO  audit     = new AuditDAO();

    public List<Member> getAllMembers()              { return memberDAO.findAll(); }
    public List<Member> searchMembers(String kw)     { return memberDAO.search(kw); }
    public Member       getMember(int id)            { return memberDAO.findById(id); }
    public int          countTotal()                 { return memberDAO.countTotal(); }

    public boolean updateMember(Member member) {
        boolean ok = memberDAO.update(member);
        if (ok) audit.log("MEMBER_UPDATED",
            SessionManager.getInstance().getDisplayName(), "MemberID: " + member.getMemberId());
        return ok;
    }

    public boolean deactivateMember(int memberId) {
        boolean ok = memberDAO.setActive(memberId, false);
        if (ok) audit.log("MEMBER_DEACTIVATED",
            SessionManager.getInstance().getDisplayName(), "MemberID: " + memberId);
        return ok;
    }

    public boolean activateMember(int memberId) {
        return memberDAO.setActive(memberId, true);
    }

    public boolean changeMemberPassword(int memberId, String newPlain) {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(newPlain, salt);
        return memberDAO.updatePassword(memberId, hash, salt);
    }

    public String validate(Member m) {
        if (m.getFullName()   == null || m.getFullName().trim().isEmpty())  return "Full name is required.";
        if (m.getEmail()      == null || !m.getEmail().contains("@"))       return "Valid email is required.";
        if (m.getNationalId() == null || m.getNationalId().trim().isEmpty()) return "National/Student ID is required.";
        return null;
    }
}
