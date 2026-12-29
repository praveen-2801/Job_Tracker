package com.Job_Tracker.job_tracker.exception;

import lombok.Getter;
import java.util.List;
import java.util.Map;

@Getter
public class DuplicateUserException extends RuntimeException {
    private final Map<String, List<String>> fieldErrors;

    public DuplicateUserException(String message, Map<String, List<String>> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors;
    }
}