package com.Job_Tracker.job_tracker.controller;

import com.Job_Tracker.job_tracker.dto.InterviewRoundRequestDto;
import com.Job_Tracker.job_tracker.dto.InterviewRoundResponseDto;
import com.Job_Tracker.job_tracker.service.InterviewRoundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interview-rounds")
@RequiredArgsConstructor
public class InterviewRoundController {

    private final InterviewRoundService interviewRoundService;

    @PostMapping
    public ResponseEntity<InterviewRoundResponseDto> create(@Valid @RequestBody InterviewRoundRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewRoundService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InterviewRoundResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(interviewRoundService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<InterviewRoundResponseDto>> getAll() {
        return ResponseEntity.ok(interviewRoundService.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<InterviewRoundResponseDto> update(@PathVariable Long id,
                                                            @Valid @RequestBody InterviewRoundRequestDto dto) {
        return ResponseEntity.ok(interviewRoundService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        interviewRoundService.delete(id);
        return ResponseEntity.noContent().build();
    }
}