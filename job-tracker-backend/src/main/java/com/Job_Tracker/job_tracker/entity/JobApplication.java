package com.Job_Tracker.job_tracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "applications",
        indexes = @Index(name = "idx_applications_user", columnList = "user_id"))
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

    // Date of the Applied stage (kept in sync with the first history row)
    private LocalDate appliedDate;

    @Column(length = 2000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    // The journey: one row per stage, oldest first
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("eventDate ASC, id ASC")
    @BatchSize(size = 50)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ApplicationStatusHistory> history = new ArrayList<>();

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