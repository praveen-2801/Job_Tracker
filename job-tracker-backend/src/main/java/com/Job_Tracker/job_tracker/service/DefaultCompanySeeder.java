package com.Job_Tracker.job_tracker.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DefaultCompanySeeder implements ApplicationRunner {

    private final DefaultCompanyService defaultCompanyService;

    @Override
    public void run(ApplicationArguments args) {
        defaultCompanyService.ensureDefaultsForAllUsers();
    }
}