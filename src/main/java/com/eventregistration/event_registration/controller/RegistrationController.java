package com.eventregistration.event_registration.controller;

import com.eventregistration.event_registration.dto.RegistrationResponse;
import com.eventregistration.event_registration.entity.Ticket;
import com.eventregistration.event_registration.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/events/{eventId}/register")
    public ResponseEntity<RegistrationResponse> register(
            @PathVariable Long eventId,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrationService.registerForEvent(eventId, email));
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/registrations/{registrationId}")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal String email) {
        registrationService.cancelRegistration(registrationId, email);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/registrations/my")
    public ResponseEntity<List<RegistrationResponse>> getMyRegistrations(
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(registrationService.getUserRegistrations(email));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/registrations/{registrationId}/ticket")
    public ResponseEntity<Ticket> getTicket(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal String email) {
        return ResponseEntity.ok(registrationService.getTicket(registrationId, email));
    }
}