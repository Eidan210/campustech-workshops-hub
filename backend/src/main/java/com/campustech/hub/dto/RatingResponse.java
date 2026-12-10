package com.campustech.hub.dto;

public record RatingResponse(
        Long id,
        Integer score,
        String comment,
        Long workshopId,
        Long userId
) {
}
