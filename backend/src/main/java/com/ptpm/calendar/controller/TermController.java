package com.ptpm.calendar.controller;

import com.ptpm.calendar.entity.Term;
import com.ptpm.calendar.service.TermService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/terms")
@RequiredArgsConstructor
@CrossOrigin("*")
public class TermController { // Note: class name should be TermController

    private final TermService termService;

    @GetMapping
    public ResponseEntity<List<Term>> getAllTerms() {
        return ResponseEntity.ok(termService.getAllTerms());
    }

    @GetMapping("/active")
    public ResponseEntity<Term> getActiveTerm() {
        return ResponseEntity.ok(termService.getActiveTerm());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Term> getTermById(@PathVariable Long id) {
        return ResponseEntity.ok(termService.getTermById(id));
    }
}
