package com.Job_Tracker.job_tracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String roleTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    private LocalDate appliedDate;

    @Column(length = 2000)
    private String notes;

    public boolean canTransitionTo(ApplicationStatus newStatus) {
        return switch (this.status) {
            case APPLIED -> newStatus == ApplicationStatus.INTERVIEWING
                    || newStatus == ApplicationStatus.REJECTED
                    || newStatus == ApplicationStatus.WITHDRAWN;
            case INTERVIEWING -> newStatus == ApplicationStatus.OFFER
                    || newStatus == ApplicationStatus.REJECTED
                    || newStatus == ApplicationStatus.WITHDRAWN;
            case OFFER -> newStatus == ApplicationStatus.WITHDRAWN;
            case REJECTED, WITHDRAWN -> false;
        };
    }
}