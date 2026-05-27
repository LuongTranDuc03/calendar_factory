package com.ptpm.calendar.service;

import com.ptpm.calendar.entity.Term;
import java.util.List;

public interface TermService {
    List<Term> getAllTerms();
    Term getTermById(Long id);
    Term getActiveTerm();
}
