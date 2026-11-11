package com.Job_Tracker.job_tracker.service;

import com.Job_Tracker.job_tracker.dto.CompanyRequestDto;
import com.Job_Tracker.job_tracker.dto.CompanyResponseDto;
import com.Job_Tracker.job_tracker.entity.Company;
import com.Job_Tracker.job_tracker.exception.ResourceNotFoundException;
import com.Job_Tracker.job_tracker.repository.CompanyRepository;
import com.Job_Tracker.job_tracker.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CurrentUser currentUser;

    public CompanyResponseDto create(CompanyRequestDto dto) {
        String username = currentUser.username();
        String name = dto.getName() == null ? "" : dto.getName().trim();

        // If the user already has this company (any capitalization), return it instead of a duplicate
        Optional<Company> existing =
                companyRepository.findFirstByUserUsernameAndNameIgnoreCaseOrderByIdAsc(username, name);
        if (existing.isPresent()) {
            return toResponseDto(existing.get());
        }

        Company company = new Company();
        company.setUser(currentUser.entity());
        company.setName(name);
        company.setWebsite(dto.getWebsite());
        return toResponseDto(companyRepository.save(company));
    }

    public CompanyResponseDto getById(Long id) {
        Company company = companyRepository.findByIdAndUserUsername(id, currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        return toResponseDto(company);
    }

    public List<CompanyResponseDto> getAll() {
        return companyRepository.findByUserUsernameOrderByNameAsc(currentUser.username()).stream()
                .map(this::toResponseDto)
                .toList();
    }

    private CompanyResponseDto toResponseDto(Company company) {
        return new CompanyResponseDto(company.getId(), company.getName(), company.getWebsite());
    }
}