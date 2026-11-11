package com.Job_Tracker.job_tracker.repository;

import com.Job_Tracker.job_tracker.entity.InterviewRound;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {

    // The rounds of one application, only if that application belongs to this user
    List<InterviewRound> findByApplicationIdAndApplicationUserUsername(Long applicationId, String username);

    // One round, only if its application belongs to this user
    Optional<InterviewRound> findByIdAndApplicationUserUsername(Long id, String username);

    // Every round that belongs to this user's applications
    List<InterviewRound> findByApplicationUserUsername(String username);

    // Removes all rounds of one application (used when the application itself is deleted)
    void deleteByApplicationId(Long applicationId);
}