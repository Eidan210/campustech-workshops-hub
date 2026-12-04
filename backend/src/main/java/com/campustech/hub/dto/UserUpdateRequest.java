package com.campustech.hub.dto;

import com.campustech.hub.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        // Optional: when null the current password is kept
        @Size(min = 12, max = 72)
        String password,

        @NotNull
        Role role

) {

}
