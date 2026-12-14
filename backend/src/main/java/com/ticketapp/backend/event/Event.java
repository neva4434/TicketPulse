package com.ticketapp.backend.event;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String venue;

    @Column(name = "starts_at", nullable = false)
    private OffsetDateTime startsAt;

    @Column(name = "regular_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal regularPrice;

    @Column(name = "student_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal studentPrice;

    @Column(name = "remaining_tickets", nullable = false)
    private int remainingTickets;
    @Column(nullable = false)
private boolean archived;
@Column(name = "image_url")
private String imageUrl;

    protected Event() {
    }
EventResponse toResponse() {
    return new EventResponse(
            id, title, category, venue, startsAt,
            regularPrice, studentPrice, remainingTickets, imageUrl);
}
}


