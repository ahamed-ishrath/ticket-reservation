package com.example.ticket_reservation.config;

import com.example.ticket_reservation.model.AppUser;
import com.example.ticket_reservation.model.Event;
import com.example.ticket_reservation.model.Role;
import com.example.ticket_reservation.repository.EventRepository;
import com.example.ticket_reservation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Seed default accounts if not already present
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .role(Role.ADMIN)
                    .build());
        }

        if (!userRepository.existsByUsername("organizer")) {
            userRepository.save(AppUser.builder()
                    .username("organizer")
                    .password(passwordEncoder.encode("organizer123"))
                    .fullName("Event Organizer")
                    .role(Role.ORGANIZER)
                    .build());
        }

        if (!userRepository.existsByUsername("customer")) {
            userRepository.save(AppUser.builder()
                    .username("customer")
                    .password(passwordEncoder.encode("customer123"))
                    .fullName("Valued Customer")
                    .role(Role.CUSTOMER)
                    .build());
        }

        // Optional sample event
        if (eventRepository.count() == 0) {
            eventRepository.save(Event.builder()
                    .name("Kelaniya Tech Fest 2026")
                    .description("Annual Technology Conference")
                    .venue("Auditorium A")
                    .eventDate(LocalDateTime.now().plusMonths(2))
                    .totalSeats(50)
                    .availableSeats(50)
                    .ticketPrice(1500.0)
                    .organizerUsername("organizer")
                    .build());
        }
    }
}
