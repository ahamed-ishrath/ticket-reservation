package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.StatsResponse;
import com.example.ticket_reservation.model.Reservation;
import com.example.ticket_reservation.model.ReservationStatus;
import com.example.ticket_reservation.repository.EventRepository;
import com.example.ticket_reservation.repository.ReservationRepository;
import com.example.ticket_reservation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    public StatsResponse getStats() {
        long totalUsers = userRepository.count();
        long totalEvents = eventRepository.count();
        List<Reservation> allReservations = reservationRepository.findAll();

        long totalReservations = allReservations.size();

        long ticketsSold = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                .mapToLong(Reservation::getSeats)
                .sum();

        double totalRevenue = allReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                .mapToDouble(Reservation::getTotalAmount)
                .sum();

        return new StatsResponse(totalUsers, totalEvents, totalReservations, ticketsSold, totalRevenue);
    }
}
