package com.ticketapp.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ticketapp.backend.entity.EventQuestion;

public interface EventQuestionRepository extends JpaRepository<EventQuestion, Long> {

    /** Etkinlik sayfasında yalnızca cevaplanmış sorular gösterilir. */
    List<EventQuestion> findByEvent_IdAndAnswerIsNotNullOrderByAskedAtDescIdDesc(Long eventId);

    /** Admin mesaj listesi: etkinlik başlığı için event birlikte yüklenir. */
    @Query("SELECT q FROM EventQuestion q JOIN FETCH q.event ORDER BY q.id")
    List<EventQuestion> findAllWithEvent();

    /** Soru hâlâ cevapsızsa cevabı yazar; iki admin aynı anda cevaplayamaz. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE EventQuestion q SET q.answer = :answer WHERE q.id = :id AND q.answer IS NULL")
    int answerIfPending(@Param("id") long id, @Param("answer") String answer);
}
