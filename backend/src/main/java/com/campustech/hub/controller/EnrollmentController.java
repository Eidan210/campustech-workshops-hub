package com.campustech.hub.controller;

import com.campustech.hub.dto.AttendeeResponse;
import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @PostMapping("/workshops/{id}/enroll")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable Long id, Authentication authentication){
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(id,authentication.getName()));
    }

    @DeleteMapping("/workshops/{id}/enroll")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication authentication){
        enrollmentService.cancel(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enrollments/my")
    @PreAuthorize("hasRole('USER')")
    public List<EnrollmentResponse> myEnrollments(Authentication authentication){
        return enrollmentService.myEnrollments(authentication.getName());
    }

    @GetMapping("/workshops/{workshopId}/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AttendeeResponse> attendees(@PathVariable Long workshopId){
        return enrollmentService.attendees(workshopId);
    }
}
