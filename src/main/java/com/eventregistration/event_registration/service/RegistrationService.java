package com.eventregistration.event_registration.service;

import com.eventregistration.event_registration.dto.RegistrationResponse;
import com.eventregistration.event_registration.entity.Event;
import com.eventregistration.event_registration.entity.Registration;
import com.eventregistration.event_registration.entity.Ticket;
import com.eventregistration.event_registration.entity.User;
import com.eventregistration.event_registration.enums.EventStatus;
import com.eventregistration.event_registration.enums.RegistrationStatus;
import com.eventregistration.event_registration.enums.TicketStatus;
import com.eventregistration.event_registration.repository.EventRepository;
import com.eventregistration.event_registration.repository.RegistrationRepository;
import com.eventregistration.event_registration.repository.TicketRepository;
import com.eventregistration.event_registration.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public RegistrationResponse registerForEvent(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findByIdAndIsDeletedFalse(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new RuntimeException("Event is not open for registration");
        }

        registrationRepository.findByUserAndEvent(user, event)
                .ifPresent(r -> {
                    if (r.getStatus() != RegistrationStatus.CANCELLED) {
                        throw new RuntimeException("You are already registered for this event");
                    }
                });

        long confirmedCount = registrationRepository
                .countConfirmedRegistrations(event);

        if (confirmedCount < event.getMaxCapacity()) {
            Registration registration = Registration.builder()
                    .user(user)
                    .event(event)
                    .status(RegistrationStatus.CONFIRMED)
                    .build();
            registration = registrationRepository.save(registration);

            Ticket ticket = Ticket.builder()
                    .registration(registration)
                    .build();
            ticketRepository.save(ticket);

            notificationService.sendRegistrationConfirmation(
                    user.getEmail(), event.getTitle());

            return mapToResponse(registration);
        }

        long waitlistCount = registrationRepository
                .countByEventAndStatus(event, RegistrationStatus.WAITLISTED);

        if (waitlistCount >= event.getWaitlistCapacity()) {
            throw new RuntimeException("Event is full and waitlist is also full");
        }

        Registration registration = Registration.builder()
                .user(user)
                .event(event)
                .status(RegistrationStatus.WAITLISTED)
                .build();
        registration = registrationRepository.save(registration);

        notificationService.sendWaitlistNotification(
                user.getEmail(), event.getTitle());

        return mapToResponse(registration);
    }

    @Transactional
    public void cancelRegistration(Long registrationId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        if (!registration.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to cancel this registration");
        }

        if (registration.getStatus() == RegistrationStatus.CANCELLED) {
            throw new RuntimeException("Registration is already cancelled");
        }

        boolean wasConfirmed = registration.getStatus() == RegistrationStatus.CONFIRMED;

        registration.setStatus(RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);

        ticketRepository.findByRegistration(registration)
                .ifPresent(ticket -> {
                    ticket.setStatus(TicketStatus.CANCELLED);
                    ticketRepository.save(ticket);
                });

        if (wasConfirmed) {
            promoteFromWaitlist(registration.getEvent());
        }
    }

    private void promoteFromWaitlist(Event event) {
        registrationRepository
                .findFirstByEventAndStatusOrderByRegisteredAtAsc(
                        event, RegistrationStatus.WAITLISTED)
                .ifPresent(waitlisted -> {
                    waitlisted.setStatus(RegistrationStatus.CONFIRMED);
                    registrationRepository.save(waitlisted);

                    Ticket ticket = Ticket.builder()
                            .registration(waitlisted)
                            .build();
                    ticketRepository.save(ticket);

                    notificationService.sendWaitlistPromotionNotification(
                            waitlisted.getUser().getEmail(),
                            event.getTitle());
                });
    }

    public List<RegistrationResponse> getUserRegistrations(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return registrationRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Ticket getTicket(Long registrationId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        if (!registration.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You are not authorized to view this ticket");
        }

        return ticketRepository.findByRegistration(registration)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    private RegistrationResponse mapToResponse(Registration registration) {
        return RegistrationResponse.builder()
                .id(registration.getId())
                .eventTitle(registration.getEvent().getTitle())
                .eventVenue(registration.getEvent().getVenue())
                .eventDate(registration.getEvent().getEventDate())
                .status(registration.getStatus())
                .registeredAt(registration.getRegisteredAt())
                .build();
    }
}
