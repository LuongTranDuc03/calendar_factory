package com.ptpm.calendar.service;

import com.ptpm.calendar.entity.Shift;
import java.util.List;

public interface ShiftService {
    List<Shift> getAllShifts();
    Shift getShiftById(Long id);
    Shift getShiftByName(String name);
}
