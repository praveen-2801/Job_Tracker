package com.Job_Tracker.job_tracker.service;


import com.Job_Tracker.job_tracker.dto.CompanyRequestDto;
import com.Job_Tracker.job_tracker.dto.CompanyResponseDto;
import com.Job_Tracker.job_tracker.entity.Company;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyResponseDto create(CompanyRequestDto dto) {
        Company company = new Company();
        company.setName(dto.getName());
        company.setWebsite(dto.getWebsite());
        Company saved = companyRepository.save(company);
        return toResponseDto(saved);
    }

    public CompanyResponseDto getById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        return toResponseDto(company);
    }

    public List<CompanyResponseDto> getAll() {
        return companyRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    private CompanyResponseDto toResponseDto(Company company) {
        return new CompanyResponseDto(company.getId(), company.getName(), company.getWebsite());
    }
}