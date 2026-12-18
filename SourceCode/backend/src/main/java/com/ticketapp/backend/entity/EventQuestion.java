package com.ticketapp.backend.entity;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Bir kullanıcının etkinlik hakkında sorduğu soru ve adminin cevabı. */
@Entity
@Table(name = "event_questions")
public class EventQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "user_uid", nullable = false)
    private String userUid;

    @Column(nullable = false, length = 500)
    private String question;

    @Column(length = 500)
    private String answer;

    @Column(name = "asked_at", nullable = false)
    private OffsetDateTime askedAt;

    protected EventQuestion() {
    }

    public EventQuestion(Event event, String userUid, String question, OffsetDateTime askedAt) {
        this.event = event;
        this.userUid = userUid;
        this.question = question;
        this.askedAt = askedAt;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public String getUserUid() { return userUid; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public OffsetDateTime getAskedAt() { return askedAt; }
}
