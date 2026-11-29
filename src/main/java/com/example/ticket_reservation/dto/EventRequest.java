package com.example.ticket_reservation.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record EventRequest(
    @NotBlank(message = "Event name is required") String name,
    String description,
    @NotBlank(message = "Venue is required") String venue,
    @NotNull(message = "Event date is required") @Future(message = "Event date must be in the future") LocalDateTime eventDate,
    @Min(value = 1, message = "Total seats must be at least 1") int totalSeats,
    @Min(value = 0, message = "Ticket price cannot be negative") double ticketPrice
) {}
