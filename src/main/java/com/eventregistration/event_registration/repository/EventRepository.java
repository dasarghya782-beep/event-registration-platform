package com.eventregistration.event_registration.repository;

import com.eventregistration.event_registration.entity.Event;
import com.eventregistration.event_registration.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByOrganiserIdAndIsDeletedFalse(Long organiserId);

    List<Event> findByStatusAndIsDeletedFalse(EventStatus status);

    Optional<Event> findByIdAndIsDeletedFalse(Long id);

    List<Event> findByStatusAndEventDateBetweenAndIsDeletedFalse(
            EventStatus status,
            LocalDateTime start,
            LocalDateTime end);
}
