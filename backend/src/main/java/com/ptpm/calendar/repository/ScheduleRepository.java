package com.ptpm.calendar.repository;

import com.ptpm.calendar.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByDateBetween(LocalDate startDate, LocalDate endDate);
    List<Schedule> findByMemberId(Long memberId);
    void deleteByMemberId(Long memberId);
    boolean existsByMemberIdAndShiftIdAndDate(Long memberId, Long shiftId, LocalDate date);
}
