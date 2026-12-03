package com.campustech.hub.dto;

import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;

import java.time.LocalDateTime;
import java.util.List;

public record WorkshopResponse(
        Long id,
        String titulo,
        String description,
        String mentor,
        String category,
        LocalDateTime startsAt,
        Integer maxCapacity,
        int cuposDisponibles,
        WorkshopStatus status,
        boolean inscripcionAbierta,
        List<WorkshopStatus> siguientesEstados
) {

    public static WorkshopResponse from(Workshop workshop){
        return new WorkshopResponse(
                workshop.getId(),
                workshop.getTitle(),
                workshop.getDescription(),
                workshop.getMentor(),
                workshop.getCategory(),
                workshop.getStartsAt(),
                workshop.getMaxCapacity(),
                workshop.getAvailableSeats(),
                workshop.getStatus(),
                workshop.isOpenForEnrollment(),
                workshop.getStatus().nextStates()
        );
    }
}
