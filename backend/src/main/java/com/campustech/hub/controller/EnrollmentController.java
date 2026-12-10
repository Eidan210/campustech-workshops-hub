package com.campustech.hub.controller;

import com.campustech.hub.dto.*;
import com.campustech.hub.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Enrollments", description = "Workshop enrollment and cancellation")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @Operation(summary = "Enroll in a workshop", description = "Enrolls the authenticated student, reserving a seat atomically. A previously cancelled enrollment is reactivated. USER only.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrollment created or reactivated"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only a USER can enroll"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Already enrolled, workshop full or not open for enrollment")
    })
    @PostMapping("/workshops/{id}/enroll")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable Long id, Authentication authentication){
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(id,authentication.getName()));
    }

    @Operation(summary = "Cancel my enrollment", description = "Cancels the authenticated student's enrollment and releases the seat. Only before the workshop starts. USER only.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enrollment cancelled"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only a USER can cancel"),
            @ApiResponse(responseCode = "404", description = "Workshop not found or not enrolled"),
            @ApiResponse(responseCode = "409", description = "Enrollment already cancelled or workshop already started")
    })
    @DeleteMapping("/workshops/{id}/enroll")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication authentication){
        enrollmentService.cancel(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "My enrollments", description = "Returns the authenticated student's enrollment history, newest first. USER only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of enrollments"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only a USER has enrollments")
    })
    @GetMapping("/enrollments/my")
    @PreAuthorize("hasRole('USER')")
    public List<EnrollmentResponse> myEnrollments(Authentication authentication){
        return enrollmentService.myEnrollments(authentication.getName());
    }

    @Operation(summary = "Get workshop attendees", description = "Returns the students with an active enrollment, in order of arrival. ADMIN only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of attendees"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only an ADMIN can see attendees"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    @GetMapping("/workshops/{workshopId}/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AttendeeResponse> attendees(@PathVariable Long workshopId){
        return enrollmentService.attendees(workshopId);
    }

    //-------------------------------------------------------------------------------------------------------------------

    @Operation(summary = "Change Attendance status", description = "Applies a valid transition: Only works if the Course is IN_COURSE or FINISHED. ADMIN only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only an ADMIN can change the status"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Status transition not allowed")
    })
    @PatchMapping("/{workshopId}/enrollments/{userId}/attendance")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkshopResponse updateAttendance(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request, @Valid @RequestBody AttendanceRequest attendanceRequest ){

    }
}
