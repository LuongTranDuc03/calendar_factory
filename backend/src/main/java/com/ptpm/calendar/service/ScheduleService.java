package com.ptpm.calendar.service;

import com.ptpm.calendar.entity.Schedule;
import java.time.LocalDate;
import java.util.List;

public interface ScheduleService {
    List<Schedule> getSchedulesBetween(LocalDate start, LocalDate end);
    List<Schedule> getSchedulesByMember(Long memberId);
    Schedule createSchedule(Schedule schedule);
    void deleteSchedule(Long id);
}
