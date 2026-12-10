package com.campustech.hub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResourceRequest(
        @Size(max = 100)
        @NotBlank(message = "El título es obligatorio")
        String title,

        @Size(max = 255)
        @NotBlank(message = "La URL es obligatoria")
        String resourceUrl
) {
}
