package com.eventregistration.event_registration.repository;

import com.eventregistration.event_registration.entity.Registration;
import com.eventregistration.event_registration.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByToken(String token);

    Optional<Ticket> findByRegistration(Registration registration);

    long countByRegistration_EventAndStatus(
            com.eventregistration.event_registration.entity.Event event,
            com.eventregistration.event_registration.enums.TicketStatus status);
}
