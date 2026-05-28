package com.eventregistration.event_registration.controller;

import com.eventregistration.event_registration.entity.Ticket;
import com.eventregistration.event_registration.enums.TicketStatus;
import com.eventregistration.event_registration.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class CheckInController {

    private final TicketRepository ticketRepository;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{token}/checkin")
    public ResponseEntity<String> checkIn(@PathVariable String token) {
        Ticket ticket = ticketRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid ticket token"));

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            return ResponseEntity.badRequest().body("Ticket is cancelled");
        }

        if (ticket.getStatus() == TicketStatus.USED) {
            return ResponseEntity.ok("Already checked in");
        }

        ticket.setStatus(TicketStatus.USED);
        ticketRepository.save(ticket);

        return ResponseEntity.ok("Check-in successful");
    }
}
