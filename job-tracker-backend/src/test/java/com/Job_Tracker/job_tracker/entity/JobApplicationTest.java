package com.Job_Tracker.job_tracker.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JobApplicationTest {

    @Test
    void appliedCanMoveToInterviewing() {
        JobApplication app = new JobApplication();
        app.setStatus(ApplicationStatus.APPLIED);

        assertTrue(app.canTransitionTo(ApplicationStatus.INTERVIEWING));
    }

    @Test
    void appliedCannotMoveDirectlyToOffer() {
        JobApplication app = new JobApplication();
        app.setStatus(ApplicationStatus.APPLIED);

        assertFalse(app.canTransitionTo(ApplicationStatus.OFFER));
    }

    @Test
    void interviewingCanMoveToOffer() {
        JobApplication app = new JobApplication();
        app.setStatus(ApplicationStatus.INTERVIEWING);

        assertTrue(app.canTransitionTo(ApplicationStatus.OFFER));
    }

    @Test
    void offerCanOnlyMoveToWithdrawn() {
        JobApplication app = new JobApplication();
        app.setStatus(ApplicationStatus.OFFER);

        assertTrue(app.canTransitionTo(ApplicationStatus.WITHDRAWN));
        assertFalse(app.canTransitionTo(ApplicationStatus.APPLIED));
        assertFalse(app.canTransitionTo(ApplicationStatus.INTERVIEWING));
    }

    @Test
    void rejectedCannotMoveAnywhere() {
        JobApplication app = new JobApplication();
        app.setStatus(ApplicationStatus.REJECTED);

        assertFalse(app.canTransitionTo(ApplicationStatus.APPLIED));
        assertFalse(app.canTransitionTo(ApplicationStatus.INTERVIEWING));
        assertFalse(app.canTransitionTo(ApplicationStatus.OFFER));
        assertFalse(app.canTransitionTo(ApplicationStatus.WITHDRAWN));
    }

    @Test
    void withdrawnCannotMoveAnywhere() {
        JobApplication app = new JobApplication();
        app.setStatus(ApplicationStatus.WITHDRAWN);

        assertFalse(app.canTransitionTo(ApplicationStatus.APPLIED));
        assertFalse(app.canTransitionTo(ApplicationStatus.OFFER));
    }
}