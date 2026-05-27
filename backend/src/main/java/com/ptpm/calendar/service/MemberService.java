package com.ptpm.calendar.service;

import com.ptpm.calendar.entity.Member;
import java.util.List;

public interface MemberService {
    List<Member> getAllMembers();
    Member getMemberById(Long id);
    Member getMemberByStudentId(String studentId);
    Member createMember(Member member);
    Member updateMember(Long id, Member memberDetails);
    void deleteMember(Long id);
}
