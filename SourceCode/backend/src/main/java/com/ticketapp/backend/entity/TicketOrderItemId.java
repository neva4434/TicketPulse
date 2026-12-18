package com.ticketapp.backend.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Sipariş kaleminin bileşik anahtarı: bir siparişte her etkinlik bir kez yer alır. */
@Embeddable
public class TicketOrderItemId implements Serializable {

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    protected TicketOrderItemId() {
    }

    public TicketOrderItemId(UUID orderId, Long eventId) {
        this.orderId = orderId;
        this.eventId = eventId;
    }

    public UUID getOrderId() { return orderId; }
    public Long getEventId() { return eventId; }

    @Override
    public boolean equals(Object other) {
        return other instanceof TicketOrderItemId that
                && Objects.equals(orderId, that.orderId)
                && Objects.equals(eventId, that.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, eventId);
    }
}
