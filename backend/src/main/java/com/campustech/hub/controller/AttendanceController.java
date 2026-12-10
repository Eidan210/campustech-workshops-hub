package com.campustech.hub.controller;

import com.campustech.hub.dto.AttendanceRequest;
import com.campustech.hub.dto.AttendanceResponse;
import com.campustech.hub.dto.RatingRequest;
import com.campustech.hub.dto.RatingResponse;
import com.campustech.hub.service.AttendanceService;
import com.campustech.hub.service.WorkshopRatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workshops/{workshopId}/enrollments/{userId}/attendance")
@Tag(name = "Attendance", description = "Asistencia a los talleres")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }


    @Operation(summary = "Marcar asistencia")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Actualizacion generada"),
            @ApiResponse(responseCode = "403", description = "Solo un admin tiene acceso"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "409", description = "Estado no permitido")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AttendanceResponse> attendance(@PathVariable Long workshopId,
                                                         @Valid @RequestBody AttendanceRequest request,
                                                         Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AttendanceService.attendance(workshopId, request, authentication.getName()));
    }
}