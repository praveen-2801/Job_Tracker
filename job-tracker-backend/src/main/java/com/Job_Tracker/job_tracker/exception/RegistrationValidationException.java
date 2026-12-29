package com.Job_Tracker.job_tracker.exception;

import lombok.Getter;
import java.util.List;
import java.util.Map;

@Getter
public class RegistrationValidationException extends RuntimeException {
    private final Map<String, List<String>> fieldErrors;

    public RegistrationValidationException(Map<String, List<String>> fieldErrors) {
        super("Please correct the highlighted fields");
        this.fieldErrors = fieldErrors;
    }
}