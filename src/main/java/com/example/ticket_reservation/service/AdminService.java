package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.StatsResponse;
import com.example.ticket_reservation.model.*;
import com.example.ticket_reservation.repository.*;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final UserRepository users;
    private final EventRepository events;
    private final ReservationRepository reservations;

    public AdminService(
            UserRepository u,
            EventRepository e,
            ReservationRepository r)

    {
        users = u;
        events = e;
        reservations = r;
    }

    public StatsResponse stats() {
        var confirmed = reservations.findByStatus(
                ReservationStatus.CONFIRMED);

        long tickets = confirmed.stream().mapToLong(Reservation::getSeats).sum();
        double revenue = confirmed.stream().mapToDouble(Reservation::getTotalAmount).sum();
        return new StatsResponse(
                users.count(),
                events.count(),
                reservations.count(),
                tickets,
                revenue);
    }
}