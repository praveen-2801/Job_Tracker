package com.Job_Tracker.job_tracker.repository;

import com.Job_Tracker.job_tracker.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    // One user's companies
    List<Company> findByUserUsername(String username);

    // One company, only if it belongs to this user
    Optional<Company> findByIdAndUserUsername(Long id, String username);

    // Same as findByUserUsername, but alphabetical (used for the dropdown)
    List<Company> findByUserUsernameOrderByNameAsc(String username);

    // Find a company by name, ignoring capitalization (used to avoid duplicates)
    Optional<Company> findFirstByUserUsernameAndNameIgnoreCaseOrderByIdAsc(String username, String name);
}