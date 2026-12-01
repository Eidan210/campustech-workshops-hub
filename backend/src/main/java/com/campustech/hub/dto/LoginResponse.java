package com.campustech.hub.dto;

public record LoginResponse(
        String token,
        String type,
        String email,
        String name,
        String role
) {

}
