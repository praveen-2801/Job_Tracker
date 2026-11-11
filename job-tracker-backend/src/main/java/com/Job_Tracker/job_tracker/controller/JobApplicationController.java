package com.Job_Tracker.job_tracker.controller;

import com.Job_Tracker.job_tracker.dto.JobApplicationRequestDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationResponseDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationUpdateRequestDto;
import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import com.Job_Tracker.job_tracker.service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @PostMapping
    public ResponseEntity<JobApplicationResponseDto> create(@Valid @RequestBody JobApplicationRequestDto dto) {
        JobApplicationResponseDto created = applicationService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<JobApplicationResponseDto>> getAll(
            @RequestParam(required = false) ApplicationStatus status, Pageable pageable) {
        return ResponseEntity.ok(applicationService.getAll(status, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponseDto> update(@PathVariable Long id,
                                                            @Valid @RequestBody JobApplicationUpdateRequestDto dto) {
        return ResponseEntity.ok(applicationService.update(id, dto));
    }

    @PostMapping("/{id}/undo")
    public ResponseEntity<JobApplicationResponseDto> undoLastMove(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.undoLastMove(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}