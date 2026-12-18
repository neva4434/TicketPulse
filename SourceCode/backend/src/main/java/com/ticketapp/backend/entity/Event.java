package com.ticketapp.backend.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Satışa sunulan etkinlik (ürün). "events" tablosuna karşılık gelir. */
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

    public Event(
            String title,
            String category,
            String venue,
            OffsetDateTime startsAt,
            BigDecimal regularPrice,
            BigDecimal studentPrice,
            int remainingTickets,
            String imageUrl) {
        updateDetails(title, category, venue, startsAt, regularPrice, studentPrice, imageUrl);
        this.remainingTickets = remainingTickets;
        this.archived = false;
    }

    public void updateDetails(
            String title,
            String category,
            String venue,
            OffsetDateTime startsAt,
            BigDecimal regularPrice,
            BigDecimal studentPrice,
            String imageUrl) {
        this.title = title;
        this.category = category;
        this.venue = venue;
        this.startsAt = startsAt;
        this.regularPrice = regularPrice;
        this.studentPrice = studentPrice;
        this.imageUrl = imageUrl == null || imageUrl.isBlank() ? null : imageUrl;
    }

    public void archive() {
        this.archived = true;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getVenue() { return venue; }
    public OffsetDateTime getStartsAt() { return startsAt; }
    public BigDecimal getRegularPrice() { return regularPrice; }
    public BigDecimal getStudentPrice() { return studentPrice; }
    public int getRemainingTickets() { return remainingTickets; }
    public boolean isArchived() { return archived; }
    public String getImageUrl() { return imageUrl; }
}
