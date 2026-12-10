package com.campustech.hub.controller;

import com.campustech.hub.dto.ResourceRequest;
import com.campustech.hub.dto.ResourceResponse;
import com.campustech.hub.service.WorkshopResourceService;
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
@Tag(name = "WorkshopsResources", description = "Workshop Resources catalog and management")
@RequiredArgsConstructor
public class WorkshopResourceController {
    private final WorkshopResourceService workshopResourceService;

    @Operation(summary = "Agregar material de apoyo a un taller")
    @PostMapping("/{workshopId}/resources")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource added to the workshop"),
            @ApiResponse(responseCode = "400", description = "Invalid data: title or URL missing or too long"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only an ADMIN can add resources"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Cannot add resources to a cancelled workshop")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResourceResponse> uploadResources(@PathVariable Long workshopId, @Valid @RequestBody ResourceRequest request){
        ResourceResponse response = workshopResourceService.addResource(workshopId,request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Listar materiales de un taller")
    @GetMapping("/{workshopId}/resources")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of resources of the workshop"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public ResponseEntity<List<ResourceResponse>> getWorkshopResources(@PathVariable Long workshopId){
        List<ResourceResponse> response = workshopResourceService.getResourcesByWorkshop(workshopId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
