package com.example.ticket_reservation.dto;

import com.example.ticket_reservation.model.Role;

import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(
                @NotBlank String fullName,
                Role role) {
}