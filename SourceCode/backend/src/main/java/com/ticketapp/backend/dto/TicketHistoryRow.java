package com.ticketapp.backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Satın alma geçmişi sorgusunun ham satırı (repository katmanından servis katmanına). */
public record TicketHistoryRow(
        UUID orderId,
        String eventTitle,
        String ticketType,
        BigDecimal unitPrice,
        OffsetDateTime purchasedAt,
        UUID ticketId,
        int ticketNumber,
        String imageUrl) {}
