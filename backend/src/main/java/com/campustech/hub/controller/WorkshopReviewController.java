package com.campustech.hub.controller;

import com.campustech.hub.dto.ReviewRequest;
import com.campustech.hub.dto.ReviewResponse;
import com.campustech.hub.service.WorkshopReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops/{workshopId}/reviews")
@Tag(name = "Workshop Reviews", description = "Reseñas de los talleres")
public class WorkshopReviewController {

    private final WorkshopReviewService reviewService;

    public WorkshopReviewController(WorkshopReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Operation(summary = "Agregar una reseña a un taller")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reseña creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado"),
            @ApiResponse(responseCode = "409", description = "El taller no ha terminado")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ReviewResponse> addReview(@PathVariable Long workshopId,
                                                    @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(workshopId, request));
    }

    @Operation(summary = "Listar reseñas de un taller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de reseñas"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long workshopId) {
        return ResponseEntity.ok(reviewService.getReviewsByWorkshop(workshopId));
    }
}
