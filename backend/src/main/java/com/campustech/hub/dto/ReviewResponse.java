package com.campustech.hub.dto;

public record ReviewResponse(
    Long id,
    Integer rating,
    String comment,
    Long workshopId,
    Long userid
){
}
