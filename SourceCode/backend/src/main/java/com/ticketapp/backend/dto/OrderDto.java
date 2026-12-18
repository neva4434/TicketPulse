package com.ticketapp.backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class OrderDto {
    private OrderDto() {}

    public record OrderRequest(List<OrderItem> items) {}

    public record OrderItem(Long eventId, String type, int quantity) {}

    public record OrderReceipt(UUID orderId, BigDecimal total) {}

    public record TicketHistoryItem(
            UUID orderId,
            String eventTitle,
            String ticketType,
            BigDecimal unitPrice,
            OffsetDateTime purchasedAt,
            String ticketCode,
            int ticketNumber,
            String imageUrl) {}
}
