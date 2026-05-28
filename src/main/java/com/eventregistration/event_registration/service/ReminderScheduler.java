package com.eventregistration.event_registration.service;

import com.eventregistration.event_registration.entity.Event;
import com.eventregistration.event_registration.entity.Registration;
import com.eventregistration.event_registration.enums.EventStatus;
import com.eventregistration.event_registration.enums.RegistrationStatus;
import com.eventregistration.event_registration.repository.EventRepository;
import com.eventregistration.event_registration.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 10 * * *")
    public void sendEventReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in24Hours = now.plusHours(24);

        List<Event> upcomingEvents = eventRepository
                .findByStatusAndEventDateBetweenAndIsDeletedFalse(
                        EventStatus.PUBLISHED, now, in24Hours);

        for (Event event : upcomingEvents) {
            List<Registration> registrations = registrationRepository
                    .findByEventAndStatus(event, RegistrationStatus.CONFIRMED);

            for (Registration registration : registrations) {
                notificationService.sendEventReminder(
                        registration.getUser().getEmail(),
                        event.getTitle());
            }
        }
    }
}
