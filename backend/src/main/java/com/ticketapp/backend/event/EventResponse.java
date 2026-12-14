package com.ticketapp.backend.event;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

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
}