package com.Job_Tracker.job_tracker.exception;

public class InvalidStatusTransitionException extends RuntimeException {

    public  InvalidStatusTransitionException(String message) {
        super(message);
    }

}
