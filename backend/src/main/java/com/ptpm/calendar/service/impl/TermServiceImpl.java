package com.ptpm.calendar.service.impl;

import com.ptpm.calendar.entity.Term;
import com.ptpm.calendar.repository.TermRepository;
import com.ptpm.calendar.service.TermService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TermServiceImpl implements TermService {

    private final TermRepository termRepository;

    @Override
    public List<Term> getAllTerms() {
        return termRepository.findAll();
    }

    @Override
    public Term getTermById(Long id) {
        return termRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Term not found with id: " + id));
    }

    @Override
    public Term getActiveTerm() {
        // Find by status "Active" or default to first term
        return termRepository.findAll().stream()
                .filter(t -> "Active".equalsIgnoreCase(t.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No active term found"));
    }
}
