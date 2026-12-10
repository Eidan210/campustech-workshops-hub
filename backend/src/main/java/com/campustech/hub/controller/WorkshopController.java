package com.campustech.hub.controller;

import com.campustech.hub.dto.AttendanceRequest;
import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.dto.WorkshopStatusRequest;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@Tag(name = "Workshops", description = "Workshop catalog and management")
@RequiredArgsConstructor
public class WorkshopController {
    private final WorkshopService workshopService;

    @Operation(summary = "Create a workshop", description = "Creates a new workshop in SCHEDULED status. ADMIN only.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Workshop created"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only an ADMIN can create workshops")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkshopResponse> create(@Valid @RequestBody WorkshopRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(workshopService.create(request));
    }

    @Operation(summary = "List workshops", description = "Returns the catalog ordered by start date. Optional filters by status and category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of workshops"),
            @ApiResponse(responseCode = "400", description = "Invalid status filter"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    @GetMapping
    public List<WorkshopResponse> listWorkshops(@RequestParam(required = false) WorkshopStatus status, @RequestParam(required = false) String category){
        return workshopService.findAll(status,category);
    }

    @Operation(summary = "Get a workshop", description = "Returns a workshop by its id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    @GetMapping("/{id}")
    public WorkshopResponse findById(@PathVariable Long id){
        return workshopService.findById(id);
    }

    @Operation(summary = "Update a workshop", description = "Updates a SCHEDULED workshop. Capacity cannot go below the occupied seats. ADMIN only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop updated"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only an ADMIN can update workshops"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Workshop cannot be edited in its current status or capacity is below occupied seats")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkshopResponse update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request){
        return workshopService.update(id,request);
    }

    @Operation(summary = "Change workshop status", description = "Applies a valid transition: SCHEDULED to IN_PROGRESS or CANCELLED, and IN_PROGRESS to FINISHED. ADMIN only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid status"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only an ADMIN can change the status"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Status transition not allowed")
    })
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkshopResponse changeStatus(@PathVariable Long id, @Valid @RequestBody WorkshopStatusRequest request){
        return workshopService.changeStatus(id,request.status());
    }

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
     return WorkshopService.updateAttendance;
    }
}
