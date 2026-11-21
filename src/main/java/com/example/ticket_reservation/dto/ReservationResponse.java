package com.example.ticket_reservation.dto;

import com.example.ticket_reservation.model.ReservationStatus;
import java.time.LocalDateTime;

public record ReservationResponse(
    String id,
    String reservationCode,
    String customerUsername,
    String eventId,
    int seats,
    double totalAmount,
    ReservationStatus status,
    LocalDateTime createdAt
) {}
