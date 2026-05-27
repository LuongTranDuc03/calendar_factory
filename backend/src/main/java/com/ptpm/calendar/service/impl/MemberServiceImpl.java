package com.ptpm.calendar.service.impl;

import com.ptpm.calendar.entity.Member;
import com.ptpm.calendar.repository.MemberRepository;
import com.ptpm.calendar.repository.ScheduleRepository;
import com.ptpm.calendar.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final ScheduleRepository scheduleRepository;

    @Override
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    @Override
    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found with id: " + id));
    }

    @Override
    public Member getMemberByStudentId(String studentId) {
        return memberRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("Member not found with student id: " + studentId));
    }

    @Override
    public Member createMember(Member member) {
        if (memberRepository.findByStudentId(member.getStudentId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã sinh viên đã tồn tại trên hệ thống!");
        }
        return memberRepository.save(member);
    }

    @Override
    public Member updateMember(Long id, Member memberDetails) {
        Member member = getMemberById(id);
        
        Optional<Member> existing = memberRepository.findByStudentId(memberDetails.getStudentId());
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã sinh viên đã được sử dụng bởi thành viên khác!");
        }

        member.setStudentId(memberDetails.getStudentId()); // In case they edit the student ID
        member.setFullName(memberDetails.getFullName());
        member.setEmail(memberDetails.getEmail());
        member.setMajor(memberDetails.getMajor());
        member.setPosition(memberDetails.getPosition());
        member.setRole(memberDetails.getRole());
        member.setLevel(memberDetails.getLevel());
        member.setColor(memberDetails.getColor());
        member.setStatus(memberDetails.getStatus());

        // New UI Fields
        member.setSemester(memberDetails.getSemester());
        member.setPhone(memberDetails.getPhone());
        member.setAddress(memberDetails.getAddress());
        member.setHometown(memberDetails.getHometown());
        member.setGpa(memberDetails.getGpa());
        member.setProjects(memberDetails.getProjects());
        member.setLeaveDate(memberDetails.getLeaveDate());

        return memberRepository.save(member);
    }

    @Override
    @Transactional
    public void deleteMember(Long id) {
        scheduleRepository.deleteByMemberId(id);
        memberRepository.deleteById(id);
    }
}
