package com.campustech.hub.dto;

public record RatingResponse(
    Long id,
    Integer rating,
    String comment,
    Long workshopId,
    Long userid
){
}
