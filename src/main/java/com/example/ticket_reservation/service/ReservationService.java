package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.ReservationRequest;
import com.example.ticket_reservation.dto.ReservationResponse;
import com.example.ticket_reservation.exception.ApiException;
import com.example.ticket_reservation.model.Event;
import com.example.ticket_reservation.model.Reservation;
import com.example.ticket_reservation.model.ReservationStatus;
import com.example.ticket_reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final EventService eventService;

    public ReservationResponse reserveTicket(ReservationRequest request, String customerUsername) {
        Event event = eventService.getEntity(request.eventId());

        // Perform atomic deduction of seats
        boolean success = eventService.takeSeats(request.eventId(), request.seats());
        if (!success) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough available seats for this event");
        }

        String reservationCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        double totalAmount = event.getTicketPrice() * request.seats();

        Reservation reservation = Reservation.builder()
                .reservationCode(reservationCode)
                .customerUsername(customerUsername)
                .eventId(event.getId())
                .seats(request.seats())
                .totalAmount(totalAmount)
                .status(ReservationStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();

        return toResponse(reservationRepository.save(reservation));
    }

    public List<ReservationResponse> getMyReservations(String customerUsername) {
        return reservationRepository.findByCustomerUsername(customerUsername).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public void cancelReservation(String id, String currentUsername, boolean isAdmin) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reservation not found with id: " + id));

        if (!isAdmin && !reservation.getCustomerUsername().equals(currentUsername)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own reservations");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        // Atomic release of seats back to the event
        eventService.releaseSeats(reservation.getEventId(), reservation.getSeats());
    }

    private ReservationResponse toResponse(Reservation res) {
        return new ReservationResponse(
                res.getId(),
                res.getReservationCode(),
                res.getCustomerUsername(),
                res.getEventId(),
                res.getSeats(),
                res.getTotalAmount(),
                res.getStatus(),
                res.getCreatedAt()
        );
    }
}
