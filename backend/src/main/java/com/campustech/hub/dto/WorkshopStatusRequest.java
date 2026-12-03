package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;
import jakarta.validation.constraints.NotNull;

public record WorkshopStatusRequest(
        @NotNull
        WorkshopStatus status
) {
}
