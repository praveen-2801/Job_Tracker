package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.InterviewRoundRequestDto;
import com.Job_Tracker.job_tracker.dto.InterviewRoundResponseDto;
import com.Job_Tracker.job_tracker.entity.InterviewRound;
import com.Job_Tracker.job_tracker.entity.JobApplication;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.InterviewRoundRepository;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import com.Job_Tracker.job_tracker.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewRoundService {

    private final InterviewRoundRepository interviewRoundRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final CurrentUser currentUser;

    public InterviewRoundResponseDto create(InterviewRoundRequestDto dto) {
        JobApplication application = findOwnedApplication(dto.getApplicationId());

        InterviewRound round = new InterviewRound();
        round.setApplication(application);
        round.setRoundType(dto.getRoundType());
        round.setScheduledDate(dto.getScheduledDate());
        round.setOutcome(dto.getOutcome());

        return toResponseDto(interviewRoundRepository.save(round));
    }

    public InterviewRoundResponseDto getById(Long id) {
        return toResponseDto(findOwnedRound(id));
    }

    public List<InterviewRoundResponseDto> getAll() {
        return interviewRoundRepository.findByApplicationUserUsername(currentUser.username()).stream()
                .map(this::toResponseDto)
                .toList();
    }

    public InterviewRoundResponseDto update(Long id, InterviewRoundRequestDto dto) {
        InterviewRound round = findOwnedRound(id);
        // The target application must also be the user's own, so a round can't be moved into someone else's
        JobApplication application = findOwnedApplication(dto.getApplicationId());

        round.setApplication(application);
        round.setRoundType(dto.getRoundType());
        round.setScheduledDate(dto.getScheduledDate());
        round.setOutcome(dto.getOutcome());

        return toResponseDto(interviewRoundRepository.save(round));
    }

    public void delete(Long id) {
        interviewRoundRepository.delete(findOwnedRound(id));
    }

    private InterviewRound findOwnedRound(Long id) {
        return interviewRoundRepository.findByIdAndApplicationUserUsername(id, currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Interview round not found: " + id));
    }

    private JobApplication findOwnedApplication(Long applicationId) {
        return jobApplicationRepository.findByIdAndUserUsername(applicationId, currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));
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