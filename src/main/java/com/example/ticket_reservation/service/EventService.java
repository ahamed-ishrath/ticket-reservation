package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.EventRequest;
import com.example.ticket_reservation.dto.EventResponse;
import com.example.ticket_reservation.exception.ApiException;
import com.example.ticket_reservation.model.Event;
import com.example.ticket_reservation.model.ReservationStatus;
import com.example.ticket_reservation.repository.EventRepository;
import com.example.ticket_reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final MongoTemplate mongoTemplate;

    public EventResponse createEvent(EventRequest request, String organizerUsername) {
        Event event = Event.builder()
                .name(request.name())
                .description(request.description())
                .venue(request.venue())
                .eventDate(request.eventDate())
                .totalSeats(request.totalSeats())
                .availableSeats(request.totalSeats())
                .ticketPrice(request.ticketPrice())
                .organizerUsername(organizerUsername)
                .build();

        return toResponse(eventRepository.save(event));
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream().map(this::toResponse).toList();
    }

    public EventResponse getEventById(String id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));
        return toResponse(event);
    }

    public EventResponse updateEvent(String id, EventRequest request, String currentUsername, boolean isAdmin) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        if (!isAdmin && !event.getOrganizerUsername().equals(currentUsername)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only update your own events");
        }

        int seatDifference = request.totalSeats() - event.getTotalSeats();
        int newAvailableSeats = event.getAvailableSeats() + seatDifference;

        if (newAvailableSeats < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Total seats cannot be less than already reserved seats");
        }

        event.setName(request.name());
        event.setDescription(request.description());
        event.setVenue(request.venue());
        event.setEventDate(request.eventDate());
        event.setTotalSeats(request.totalSeats());
        event.setAvailableSeats(newAvailableSeats);
        event.setTicketPrice(request.ticketPrice());

        return toResponse(eventRepository.save(event));
    }

    public void deleteEvent(String id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));

        // Block event deletion if there are active confirmed reservations
        if (reservationRepository.existsByEventIdAndStatus(id, ReservationStatus.CONFIRMED)) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot delete event with confirmed reservations");
        }

        eventRepository.delete(event);
    }

    // Atomic seat take: availableSeats >= seats
    public boolean takeSeats(String eventId, int seats) {
        Query query = new Query(Criteria.where("_id").is(eventId).and("availableSeats").gte(seats));
        Update update = new Update().inc("availableSeats", -seats);
        Event updated = mongoTemplate.findAndModify(query, update, FindAndModifyOptions.options().returnNew(true), Event.class);
        return updated != null;
    }

    // Atomic seat release on cancellation
    public void releaseSeats(String eventId, int seats) {
        Query query = new Query(Criteria.where("_id").is(eventId));
        Update update = new Update().inc("availableSeats", seats);
        mongoTemplate.updateFirst(query, update, Event.class);
    }

    public Event getEntity(String id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found: " + id));
    }

    private EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getVenue(),
                event.getEventDate(),
                event.getTotalSeats(),
                event.getAvailableSeats(),
                event.getTicketPrice(),
                event.getOrganizerUsername()
        );
    }
}
