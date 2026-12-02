package com.campustech.hub.dto;

import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.EnrollmentStatus;
import com.campustech.hub.model.WorkshopStatus;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long workshopId,
        String workshopTitulo,
        EnrollmentStatus status,
        boolean cancelable,
        LocalDateTime enrolledAt
) {
    public static EnrollmentResponse from(Enrollment enrollment){
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getWorkshop().getId(),
                enrollment.getWorkshop().getTitle(),
                enrollment.getStatus(),
                enrollment.getStatus()==EnrollmentStatus.ACTIVE && enrollment.getWorkshop().getStatus()==WorkshopStatus.SCHEDULED,
                enrollment.getEnrolledAt()
        );
    }
}
