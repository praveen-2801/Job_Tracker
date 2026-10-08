package com.Job_Tracker.job_tracker.repository;


import com.Job_Tracker.job_tracker.entity.JobApplication;
import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    Page<JobApplication> findByStatus(ApplicationStatus status, Pageable pageable);
}