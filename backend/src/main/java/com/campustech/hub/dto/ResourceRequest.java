package com.campustech.hub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO que recibe los datos enviados por el cliente.
// EXAMEN: adaptar los campos y las validaciones al enunciado.
public record ResourceRequest(

        // No permite valores nulos, vacíos o solo espacios.
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100)
        String title,

        // EXAMEN: cambiar la longitud máxima si el ejercicio lo pide.
        @NotBlank(message = "La URL es obligatoria")
        @Size(max = 255)
        String resourceUrl

) {
}
