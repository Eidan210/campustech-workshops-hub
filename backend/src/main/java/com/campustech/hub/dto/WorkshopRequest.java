package com.campustech.hub.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record WorkshopRequest(

        @NotBlank
        @Size(max = 150)
        String title,

        @NotBlank
        @Size(max = 500)
        String description,

        @NotBlank
        @Size(max = 255)
        String mentor,

        @NotBlank
        @Size(max = 255)
        String category,

        @Future
        @NotNull
        LocalDateTime startsAt,

        @NotNull
        @Positive
        Integer maxCapacity
) {
}
