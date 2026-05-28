package com.eventregistration.event_registration.service;

import com.eventregistration.event_registration.dto.CreateEventRequest;
import com.eventregistration.event_registration.dto.EventResponse;
import com.eventregistration.event_registration.entity.Event;
import com.eventregistration.event_registration.entity.User;
import com.eventregistration.event_registration.enums.EventStatus;
import com.eventregistration.event_registration.repository.EventRepository;
import com.eventregistration.event_registration.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventResponse createEvent(CreateEventRequest request, String organiserEmail) {
        User organiser = userRepository.findByEmail(organiserEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = Event.builder()
                .organiser(organiser)
                .title(request.getTitle())
                .description(request.getDescription())
                .venue(request.getVenue())
                .eventDate(request.getEventDate())
                .maxCapacity(request.getMaxCapacity())
                .waitlistCapacity(request.getWaitlistCapacity())
                .price(request.getPrice())
                .status(EventStatus.DRAFT)
                .build();

        Event saved = eventRepository.save(event);
        return mapToResponse(saved);
    }

    public EventResponse publishEvent(Long eventId, String organiserEmail) {
        Event event = getEventForOrganiser(eventId, organiserEmail);

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new RuntimeException("Only DRAFT events can be published");
        }

        event.setStatus(EventStatus.PUBLISHED);
        return mapToResponse(eventRepository.save(event));
    }

    public EventResponse cancelEvent(Long eventId, String organiserEmail) {
        Event event = getEventForOrganiser(eventId, organiserEmail);

        if (event.getStatus() == EventStatus.COMPLETED ||
                event.getStatus() == EventStatus.CANCELLED) {
            throw new RuntimeException("Event cannot be cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);
        return mapToResponse(eventRepository.save(event));
    }

    public EventResponse getEvent(Long eventId) {
        Event event = eventRepository.findByIdAndIsDeletedFalse(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return mapToResponse(event);
    }

    public List<EventResponse> getPublishedEvents() {
        return eventRepository.findByStatusAndIsDeletedFalse(EventStatus.PUBLISHED)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<EventResponse> getOrganiserEvents(String organiserEmail) {
        User organiser = userRepository.findByEmail(organiserEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return eventRepository.findByOrganiserIdAndIsDeletedFalse(organiser.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void deleteEvent(Long eventId, String organiserEmail) {
        Event event = getEventForOrganiser(eventId, organiserEmail);
        event.setDeleted(true);
        eventRepository.save(event);
    }

    private Event getEventForOrganiser(Long eventId, String organiserEmail) {
        Event event = eventRepository.findByIdAndIsDeletedFalse(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getOrganiser().getEmail().equals(organiserEmail)) {
            throw new RuntimeException("You are not authorized to modify this event");
        }

        return event;
    }

    private EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .venue(event.getVenue())
                .eventDate(event.getEventDate())
                .maxCapacity(event.getMaxCapacity())
                .waitlistCapacity(event.getWaitlistCapacity())
                .price(event.getPrice())
                .status(event.getStatus())
                .isFeatured(event.isFeatured())
                .organiserName(event.getOrganiser().getName())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
