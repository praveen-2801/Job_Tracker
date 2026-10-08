package com.Job_Tracker.job_tracker.repository;

import com.Job_Tracker.job_tracker.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CompanyRepository extends JpaRepository<Company, Long> {

}
