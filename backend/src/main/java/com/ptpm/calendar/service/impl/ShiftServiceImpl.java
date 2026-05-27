package com.ptpm.calendar.service.impl;

import com.ptpm.calendar.entity.Shift;
import com.ptpm.calendar.repository.ShiftRepository;
import com.ptpm.calendar.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftServiceImpl implements ShiftService {

    private final ShiftRepository shiftRepository;

    @Override
    public List<Shift> getAllShifts() {
        return shiftRepository.findAll();
    }

    @Override
    public Shift getShiftById(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Shift not found with id: " + id));
    }

    @Override
    public Shift getShiftByName(String name) {
        return shiftRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Shift not found with name: " + name));
    }
}
