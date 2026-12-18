package com.ticketapp.backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.ticketapp.backend.entity.Event;

public record EventResponse(
        Long id,
        String title,
        String category,
        String venue,
        OffsetDateTime startsAt,
        BigDecimal regularPrice,
        BigDecimal studentPrice,
        int remainingTickets,
        String imageUrl) {

    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getCategory(),
                event.getVenue(),
                event.getStartsAt(),
                event.getRegularPrice(),
                event.getStudentPrice(),
                event.getRemainingTickets(),
                event.getImageUrl());
    }
}
