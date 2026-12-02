package com.campustech.hub.dto;

import com.campustech.hub.model.Enrollment;

import java.time.LocalDateTime;

public record AttendeeResponse(
        Long userId,
        String userName,
        String email,
        LocalDateTime enrolledAt
) {
    public static AttendeeResponse from(Enrollment enrollment){
        return new AttendeeResponse(
            enrollment.getUser().getId(),
            enrollment.getUser().getName(),
            enrollment.getUser().getEmail(),
            enrollment.getEnrolledAt()
        );
    }
}
