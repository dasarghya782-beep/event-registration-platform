package com.eventregistration.event_registration.controller;

import com.eventregistration.event_registration.enums.RegistrationStatus;
import com.eventregistration.event_registration.enums.TicketStatus;
import com.eventregistration.event_registration.repository.EventRepository;
import com.eventregistration.event_registration.repository.RegistrationRepository;
import com.eventregistration.event_registration.repository.TicketRepository;
import com.eventregistration.event_registration.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/events/{eventId}/stats")
    public ResponseEntity<Map<String, Object>> getEventStats(
            @PathVariable Long eventId) {

        var event = eventRepository.findByIdAndIsDeletedFalse(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        long confirmed = registrationRepository
                .countByEventAndStatus(event, RegistrationStatus.CONFIRMED);
        long waitlisted = registrationRepository
                .countByEventAndStatus(event, RegistrationStatus.WAITLISTED);
        long cancelled = registrationRepository
                .countByEventAndStatus(event, RegistrationStatus.CANCELLED);
        long checkedIn = ticketRepository
                .countByRegistration_EventAndStatus(event, TicketStatus.USED);

        BigDecimal revenue = event.getPrice()
                .multiply(BigDecimal.valueOf(confirmed));

        Map<String, Object> stats = new HashMap<>();
        stats.put("eventTitle", event.getTitle());
        stats.put("confirmedRegistrations", confirmed);
        stats.put("waitlistedRegistrations", waitlisted);
        stats.put("cancelledRegistrations", cancelled);
        stats.put("checkedIn", checkedIn);
        stats.put("checkInRate", confirmed > 0 ?
                (checkedIn * 100.0 / confirmed) + "%" : "0%");
        stats.put("totalRevenue", revenue);
        stats.put("maxCapacity", event.getMaxCapacity());
        stats.put("availableSeats", event.getMaxCapacity() - confirmed);

        return ResponseEntity.ok(stats);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/events/{eventId}/feature")
    public ResponseEntity<String> featureEvent(@PathVariable Long eventId) {
        var event = eventRepository.findByIdAndIsDeletedFalse(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        event.setFeatured(true);
        eventRepository.save(event);
        return ResponseEntity.ok("Event featured successfully");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/events/{eventId}/suppress")
    public ResponseEntity<String> suppressEvent(@PathVariable Long eventId) {
        var event = eventRepository.findByIdAndIsDeletedFalse(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        event.setFeatured(false);
        eventRepository.save(event);
        return ResponseEntity.ok("Event suppressed successfully");
    }
}
