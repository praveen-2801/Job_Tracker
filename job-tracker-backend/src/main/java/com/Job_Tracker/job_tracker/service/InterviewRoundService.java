package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.InterviewRoundRequestDto;
import com.Job_Tracker.job_tracker.dto.InterviewRoundResponseDto;
import com.Job_Tracker.job_tracker.entity.InterviewRound;
import com.Job_Tracker.job_tracker.entity.JobApplication;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.InterviewRoundRepository;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewRoundService {

    private final InterviewRoundRepository interviewRoundRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public InterviewRoundResponseDto create(InterviewRoundRequestDto dto) {
        JobApplication application = jobApplicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + dto.getApplicationId()));

        InterviewRound round = new InterviewRound();
        round.setApplication(application);
        round.setRoundType(dto.getRoundType());
        round.setScheduledDate(dto.getScheduledDate());
        round.setOutcome(dto.getOutcome());

        InterviewRound saved = interviewRoundRepository.save(round);
        return toResponseDto(saved);
    }

    public InterviewRoundResponseDto getById(Long id) {
        InterviewRound round = interviewRoundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview round not found: " + id));
        return toResponseDto(round);
    }

    public List<InterviewRoundResponseDto> getAll() {
        return interviewRoundRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    public InterviewRoundResponseDto update(Long id, InterviewRoundRequestDto dto) {
        InterviewRound round = interviewRoundRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview round not found: " + id));

        JobApplication application = jobApplicationRepository.findById(dto.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + dto.getApplicationId()));

        round.setApplication(application);
        round.setRoundType(dto.getRoundType());
        round.setScheduledDate(dto.getScheduledDate());
        round.setOutcome(dto.getOutcome());

        return toResponseDto(interviewRoundRepository.save(round));
    }

    public void delete(Long id) {
        if (!interviewRoundRepository.existsById(id)) {
            throw new ResourceNotFoundException("Interview round not found: " + id);
        }
        interviewRoundRepository.deleteById(id);
    }

    private InterviewRoundResponseDto toResponseDto(InterviewRound round) {
        return new InterviewRoundResponseDto(
                round.getId(),
                round.getApplication().getId(),
                round.getApplication().getRoleTitle(),
                round.getRoundType(),
                round.getScheduledDate(),
                round.getOutcome()
        );
    }
}