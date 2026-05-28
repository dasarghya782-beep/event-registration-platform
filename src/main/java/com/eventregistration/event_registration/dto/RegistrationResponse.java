package com.eventregistration.event_registration.dto;

import com.eventregistration.event_registration.enums.RegistrationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RegistrationResponse {
    private Long id;
    private String eventTitle;
    private String eventVenue;
    private LocalDateTime eventDate;
    private RegistrationStatus status;
    private LocalDateTime registeredAt;
}