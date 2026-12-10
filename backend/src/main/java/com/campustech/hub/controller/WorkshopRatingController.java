package com.campustech.hub.controller;

import com.campustech.hub.dto.RatingRequest;
import com.campustech.hub.dto.RatingResponse;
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
@RequestMapping("/api/workshops/{workshopId}/ratings")
@Tag(name = "Workshop Ratings", description = "Calificaciones de los talleres")
public class WorkshopRatingController {

    private final WorkshopRatingService ratingService;

    public WorkshopRatingController(WorkshopRatingService ratingService) {
        this.ratingService = ratingService;
    }

    @Operation(summary = "Calificar un taller finalizado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Calificación creada"),
            @ApiResponse(responseCode = "400", description = "Puntaje fuera de 1 a 5"),
            @ApiResponse(responseCode = "403", description = "Solo un USER puede calificar"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado"),
            @ApiResponse(responseCode = "409", description = "Taller no finalizado o usuario no inscrito")
    })
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<RatingResponse> rate(@PathVariable Long workshopId,
                                               @Valid @RequestBody RatingRequest request,
                                               Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ratingService.rate(workshopId, request, authentication.getName()));
    }
}
