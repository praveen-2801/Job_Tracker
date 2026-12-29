package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.JobApplicationRequestDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationResponseDto;
import com.Job_Tracker.job_tracker.dto.JobApplicationUpdateRequestDto;
import com.Job_Tracker.job_tracker.dto.StatusEventDto;
import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import com.Job_Tracker.job_tracker.entity.ApplicationStatusHistory;
import com.Job_Tracker.job_tracker.entity.Company;
import com.Job_Tracker.job_tracker.entity.JobApplication;
import com.Job_Tracker.job_tracker.exception.InvalidDateException;
import com.Job_Tracker.job_tracker.exception.InvalidStatusTransitionException;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import com.Job_Tracker.job_tracker.repository.InterviewRoundRepository;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import com.Job_Tracker.job_tracker.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;
    private final InterviewRoundRepository interviewRoundRepository;
    private final CurrentUser currentUser;

    public JobApplicationResponseDto create(JobApplicationRequestDto dto) {
        Company company = companyRepository
                .findByIdAndUserUsername(dto.getCompanyId(), currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + dto.getCompanyId()));

        if (dto.getStatus() != ApplicationStatus.APPLIED) {
            throw new InvalidStatusTransitionException("New applications must start with the Applied status");
        }

        LocalDate today = LocalDate.now();
        LocalDate appliedDate = dto.getAppliedDate() != null ? dto.getAppliedDate() : today;
        // The form fixes the applied date to the user's own "today". One day either side is allowed so a
        // user whose time zone differs from the server's isn't rejected when the dates don't line up.
        if (appliedDate.isBefore(today.minusDays(1)) || appliedDate.isAfter(today.plusDays(1))) {
            throw new InvalidDateException("The applied date must be today’s date");
        }

        JobApplication application = new JobApplication();
        application.setUser(currentUser.entity());
        application.setCompany(company);
        application.setRoleTitle(dto.getRoleTitle());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(appliedDate);
        application.setNotes(dto.getNotes());
        addEvent(application, ApplicationStatus.APPLIED, appliedDate);

        return toResponseDto(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public JobApplicationResponseDto getById(Long id) {
        return toResponseDto(findOwned(id));
    }

    @Transactional(readOnly = true)
    public Page<JobApplicationResponseDto> getAll(ApplicationStatus status, Pageable pageable) {
        String username = currentUser.username();
        Page<JobApplication> applications;

        if (status != null) {
            applications = applicationRepository.findByUserUsernameAndStatus(username, status, pageable);
        } else {
            applications = applicationRepository.findByUserUsername(username, pageable);
        }

        return applications.map(this::toResponseDto);
    }

    public JobApplicationResponseDto update(Long id, JobApplicationUpdateRequestDto dto) {
        JobApplication application = findOwned(id);

        ApplicationStatus current = application.getStatus();
        ApplicationStatus next = dto.getStatus();
        ApplicationStatusHistory latest = latestEntry(application);

        if (next != current) {
            // Moving to a new stage
            if (!application.canTransitionTo(next)) {
                throw new InvalidStatusTransitionException(
                        "Cannot change status from " + current + " to " + next);
            }
            LocalDate date = dto.getStatusDate() != null ? dto.getStatusDate() : LocalDate.now();
            if (date.isBefore(latest.getEventDate())) {
                throw new InvalidDateException(dateName(next) + " date cannot be earlier than the "
                        + dateName(current).toLowerCase() + " date (" + latest.getEventDate() + ")");
            }
            addEvent(application, next, date);
            application.setStatus(next);

        } else if (dto.getStatusDate() != null) {
            // Same stage: the user is correcting its date. It can't go before the stage that came before it.
            List<ApplicationStatusHistory> history = application.getHistory();
            if (history.size() > 1) {
                ApplicationStatusHistory previous = history.get(history.size() - 2);
                if (dto.getStatusDate().isBefore(previous.getEventDate())) {
                    throw new InvalidDateException(dateName(current) + " date cannot be earlier than the "
                            + dateName(previous.getStatus()).toLowerCase() + " date ("
                            + previous.getEventDate() + ")");
                }
            }
            latest.setEventDate(dto.getStatusDate());
            if (current == ApplicationStatus.APPLIED) {
                application.setAppliedDate(dto.getStatusDate());
            }
        }

        // The company and the owner are intentionally never touched here.
        application.setRoleTitle(dto.getRoleTitle());
        application.setNotes(dto.getNotes());

        return toResponseDto(applicationRepository.save(application));
    }

    /** Removes the newest stage and puts the application back in the stage before it. */
    public JobApplicationResponseDto undoLastMove(Long id) {
        JobApplication application = findOwned(id);
        List<ApplicationStatusHistory> history = application.getHistory();

        // The first row (Applied) is the starting point and can never be undone
        if (history.size() < 2) {
            throw new InvalidStatusTransitionException("There is no stage change to undo");
        }

        history.remove(history.size() - 1);   // orphanRemoval deletes the row from the database
        application.setStatus(history.get(history.size() - 1).getStatus());

        return toResponseDto(applicationRepository.save(application));
    }

    public void delete(Long id) {
        JobApplication application = findOwned(id);
        // Interview rounds point at the application, so they must go first (history rows cascade on their own)
        interviewRoundRepository.deleteByApplicationId(application.getId());
        applicationRepository.delete(application);
    }

    // Single choke point: every read, update and delete goes through here
    private JobApplication findOwned(Long id) {
        return applicationRepository.findByIdAndUserUsername(id, currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
    }

    private void addEvent(JobApplication application, ApplicationStatus status, LocalDate date) {
        ApplicationStatusHistory event = new ApplicationStatusHistory();
        event.setApplication(application);
        event.setStatus(status);
        event.setEventDate(date);
        application.getHistory().add(event);
    }

    private ApplicationStatusHistory latestEntry(JobApplication application) {
        List<ApplicationStatusHistory> history = application.getHistory();
        if (history.isEmpty()) {
            // Safety net for rows created before history existed (the startup backfill normally covers these)
            LocalDate date = application.getAppliedDate() != null ? application.getAppliedDate() : LocalDate.now();
            addEvent(application, application.getStatus(), date);
        }
        return history.get(history.size() - 1);
    }

    private String dateName(ApplicationStatus status) {
        return switch (status) {
            case APPLIED -> "Applied";
            case INTERVIEWING -> "Interview";
            case OFFER -> "Offer";
            case REJECTED -> "Rejection";
            case WITHDRAWN -> "Withdrawal";
        };
    }

    private JobApplicationResponseDto toResponseDto(JobApplication application) {
        List<StatusEventDto> events = application.getHistory().stream()
                .map(h -> new StatusEventDto(h.getStatus(), h.getEventDate()))
                .toList();
        LocalDate statusDate = events.isEmpty()
                ? application.getAppliedDate()
                : events.get(events.size() - 1).getDate();

        return new JobApplicationResponseDto(
                application.getId(),
                application.getCompany().getName(),
                application.getRoleTitle(),
                application.getStatus(),
                application.getAppliedDate(),
                statusDate,
                application.getNotes(),
                events
        );
    }
}