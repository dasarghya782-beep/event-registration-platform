package com.eventregistration.event_registration.repository;

import com.eventregistration.event_registration.entity.Event;
import com.eventregistration.event_registration.entity.Registration;
import com.eventregistration.event_registration.entity.User;
import com.eventregistration.event_registration.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    Optional<Registration> findByUserAndEvent(User user, Event event);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event = :event AND r.status = 'CONFIRMED'")
    long countConfirmedRegistrations(@Param("event") Event event);

    long countByEventAndStatus(Event event, RegistrationStatus status);

    Optional<Registration> findFirstByEventAndStatusOrderByRegisteredAtAsc(
            Event event, RegistrationStatus status);

    List<Registration> findByEventAndStatus(Event event, RegistrationStatus status);

    List<Registration> findByUser(User user);
}
