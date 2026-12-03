package com.campustech.hub.controller;

import com.campustech.hub.dto.WorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.dto.WorkshopStatusRequest;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.service.WorkshopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@RequiredArgsConstructor
public class WorkshopController {
    private final WorkshopService workshopService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkshopResponse> create(@Valid @RequestBody WorkshopRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(workshopService.create(request));
    }

    @GetMapping
    public List<WorkshopResponse> listWorkshops(@RequestParam(required = false) WorkshopStatus status, @RequestParam(required = false) String category){
        return workshopService.findAll(status,category);
    }

    @GetMapping("/{id}")
    public WorkshopResponse findById(@PathVariable Long id){
        return workshopService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkshopResponse update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request){
        return workshopService.update(id,request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkshopResponse changeStatus(@PathVariable Long id, @Valid @RequestBody WorkshopStatusRequest request){
        return workshopService.changeStatus(id,request.status());
    }
}
