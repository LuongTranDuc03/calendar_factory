package com.ptpm.calendar.service.impl;

import com.ptpm.calendar.entity.Member;
import com.ptpm.calendar.entity.Schedule;
import com.ptpm.calendar.repository.MemberRepository;
import com.ptpm.calendar.repository.ScheduleRepository;
import com.ptpm.calendar.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;

    @Override
    public List<Schedule> getSchedulesBetween(LocalDate start, LocalDate end) {
        return scheduleRepository.findByDateBetween(start, end);
    }

    @Override
    public List<Schedule> getSchedulesByMember(Long memberId) {
        return scheduleRepository.findByMemberId(memberId);
    }

    @Override
    public Schedule createSchedule(Schedule schedule) {
        if (schedule.getMember() == null || schedule.getMember().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thành viên đăng ký không hợp lệ!");
        }
        
        Member member = memberRepository.findById(schedule.getMember().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không tìm thấy thành viên trên hệ thống!"));

        if ("Đã nghỉ".equals(member.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể xếp lịch cho thành viên đã nghỉ!");
        }

        if (scheduleRepository.existsByMemberIdAndShiftIdAndDate(
                member.getId(),
                schedule.getShift().getId(),
                schedule.getDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thành viên này đã đăng ký ca trực này rồi!");
        }

        return scheduleRepository.save(schedule);
    }

    @Override
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }
}
