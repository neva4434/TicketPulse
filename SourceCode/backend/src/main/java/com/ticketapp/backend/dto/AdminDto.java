package com.ticketapp.backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Admin paneli (ürün ekleme, stok, mesajlar) için istek ve yanıt nesneleri. */
public final class AdminDto {
    private AdminDto() {}

    public record StockUpdate(Integer expected, Integer remaining) {}

    public record NewEvent(
            String title,
            String category,
            String venue,
            OffsetDateTime startsAt,
            BigDecimal regularPrice,
            BigDecimal studentPrice,
            Integer remainingTickets,
            String imageUrl) {}

    public record Reply(String answer) {}

    public record Message(
            long id,
            @JsonProperty("event_title") String eventTitle,
            String question,
            String answer) {}

    public record Stock(
            long id, String title, @JsonProperty("remaining_tickets") int remainingTickets) {}
}
