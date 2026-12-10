package com.campustech.hub.controller;

import com.campustech.hub.dto.ReviewRequest;
import com.campustech.hub.dto.ReviewResponse;
import com.campustech.hub.service.WorkshopReviewService;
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
@RequestMapping("/api/workshops/{workshopId}/reviews")
@Tag(name = "Reviews", description = "Workshop reviews")
@RequiredArgsConstructor
public class WorkshopReviewController {

    private final WorkshopReviewService workshopReviewService;

    @Operation(summary = "Review a workshop", description = "The authenticated student reviews a finished workshop they were enrolled in. One review per student. USER only.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Review created"),
            @ApiResponse(responseCode = "400", description = "Invalid rating or comment"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only a USER can review"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Workshop not finished, not enrolled or already reviewed")
    })
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReviewResponse> addReview(@PathVariable Long workshopId,
                                                    @Valid @RequestBody ReviewRequest request,
                                                    Authentication authentication) {
        ReviewResponse response = workshopReviewService.addReview(workshopId, authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get workshop reviews", description = "Returns all reviews of a workshop. Any authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of reviews"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long workshopId) {
        return ResponseEntity.ok(workshopReviewService.getReviewsByWorkshop(workshopId));
    }
}
