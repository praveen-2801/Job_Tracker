package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.entity.ApplicationStatusHistory;
import com.Job_Tracker.job_tracker.entity.JobApplication;
import com.Job_Tracker.job_tracker.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Gives applications that were created before the history table existed a starting history row. */
@Component
@RequiredArgsConstructor
public class HistoryBackfillRunner implements ApplicationRunner {

    private final JobApplicationRepository applicationRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (JobApplication application : applicationRepository.findAllWithoutHistory()) {
            ApplicationStatusHistory event = new ApplicationStatusHistory();
            event.setApplication(application);
            event.setStatus(application.getStatus());
            event.setEventDate(application.getAppliedDate() != null
                    ? application.getAppliedDate() : LocalDate.now());
            application.getHistory().add(event);
        }
    }
}