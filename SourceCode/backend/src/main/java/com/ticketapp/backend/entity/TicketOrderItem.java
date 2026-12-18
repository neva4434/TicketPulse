package com.ticketapp.backend.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Satın alma geçmişindeki bir sipariş kalemi (tarihli). */
@Entity
@Table(name = "ticket_order_items")
public class TicketOrderItem {

    @EmbeddedId
    private TicketOrderItemId id;

    @Column(name = "user_uid", nullable = false)
    private String userUid;

    @Column(name = "event_title", nullable = false)
    private String eventTitle;

    @Column(name = "ticket_type", nullable = false)
    private String ticketType;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "purchased_at", nullable = false)
    private OffsetDateTime purchasedAt;

    protected TicketOrderItem() {
    }

    public TicketOrderItem(
            TicketOrderItemId id,
            String userUid,
            String eventTitle,
            String ticketType,
            int quantity,
            BigDecimal unitPrice,
            OffsetDateTime purchasedAt) {
        this.id = id;
        this.userUid = userUid;
        this.eventTitle = eventTitle;
        this.ticketType = ticketType;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.purchasedAt = purchasedAt;
    }

    public TicketOrderItemId getId() { return id; }
    public String getUserUid() { return userUid; }
    public String getEventTitle() { return eventTitle; }
    public String getTicketType() { return ticketType; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public OffsetDateTime getPurchasedAt() { return purchasedAt; }
}
