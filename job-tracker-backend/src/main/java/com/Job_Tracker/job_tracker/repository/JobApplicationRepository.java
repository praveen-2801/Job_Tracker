package com.Job_Tracker.job_tracker.repository;


import com.Job_Tracker.job_tracker.entity.JobApplication;
import com.Job_Tracker.job_tracker.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    // All of one user's applications (paged)
    Page<JobApplication> findByUserUsername(String username, Pageable pageable);

    // One user's applications filtered by status (replaces the old findByStatus)
    Page<JobApplication> findByUserUsernameAndStatus(String username, ApplicationStatus status, Pageable pageable);

    // One application, only if it belongs to this user
    Optional<JobApplication> findByIdAndUserUsername(Long id, String username);

    // Applications that have no history rows yet (used once at startup to fill in old data)
    @Query("select a from JobApplication a where not exists " +
            "(select 1 from ApplicationStatusHistory h where h.application = a)")
    List<JobApplication> findAllWithoutHistory();
}