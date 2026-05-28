package com.eventregistration.event_registration.dto;

import com.eventregistration.event_registration.enums.EventStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private String venue;
    private LocalDateTime eventDate;
    private int maxCapacity;
    private int waitlistCapacity;
    private BigDecimal price;
    private EventStatus status;
    private boolean isFeatured;
    private String organiserName;
    private LocalDateTime createdAt;
}