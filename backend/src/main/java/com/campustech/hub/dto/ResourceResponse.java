package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopResource;

// DTO que define la información devuelta al cliente.
// EXAMEN: agregar o quitar campos según la respuesta solicitada.
public record ResourceResponse(
        Long id,
        String title,
        String resourceUrl,
        Long workshopId
) {

    // Convierte una entidad en un DTO de respuesta.
    // EXAMEN: adaptar los getters a los atributos de la nueva entidad.
    public static ResourceResponse from(WorkshopResource resource) {
        return new ResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getResourceUrl(),

                // Obtiene únicamente el ID del taller relacionado.
                resource.getWorkshop().getId()
        );
    }
}
