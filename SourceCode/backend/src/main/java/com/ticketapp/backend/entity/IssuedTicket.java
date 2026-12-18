package com.ticketapp.backend.entity;

import java.util.UUID;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Bir sipariş kalemi için üretilen tekil bilet. Satırları veritabanı oluşturur,
 * uygulama yalnızca okur.
 */
@Entity
@Immutable
@Table(name = "issued_tickets")
public class IssuedTicket {

    @Id
    @Column(name = "ticket_id")
    private UUID ticketId;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "ticket_number", nullable = false)
    private int ticketNumber;

    protected IssuedTicket() {
    }

    public UUID getTicketId() { return ticketId; }
    public UUID getOrderId() { return orderId; }
    public Long getEventId() { return eventId; }
    public int getTicketNumber() { return ticketNumber; }
}
