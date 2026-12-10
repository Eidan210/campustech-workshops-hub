package com.campustech.hub.model;

import com.campustech.hub.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_enrollment_user_workshop",
                columnNames = {"user_id", "workshop_id"}
        ))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Enrollment {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status;

    @Column(nullable = false)
    private LocalDateTime enrolledAt;

    @Column
    private LocalDateTime cancelledAt;

    @Column
    private Boolean attended;

    public Enrollment(User user, Workshop workshop, LocalDateTime enrolledAt) {
        this.user = user;
        this.workshop = workshop;
        this.enrolledAt = enrolledAt;
        this.status = EnrollmentStatus.ACTIVE;
    }

    public Enrollment(Boolean attended) {
        this.attended = attended;
    }

    public void cancel(LocalDateTime now){
        if(status == EnrollmentStatus.CANCELLED){
            throw new BusinessRuleException("This enrollment is already cancelled");
        }

        status = EnrollmentStatus.CANCELLED;
        cancelledAt = now;
    }

    public void reactivate(LocalDateTime now){
        if(status == EnrollmentStatus.ACTIVE){
            throw new BusinessRuleException("This enrollment is already active");
        }

        status = EnrollmentStatus.ACTIVE;
        enrolledAt = now;
        cancelledAt = null;
    }
}
