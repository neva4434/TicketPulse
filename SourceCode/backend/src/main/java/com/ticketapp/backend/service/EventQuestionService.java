package com.ticketapp.backend.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticketapp.backend.dto.EventQuestionDto.QuestionAnswer;
import com.ticketapp.backend.dto.EventQuestionDto.QuestionRequest;
import com.ticketapp.backend.entity.Event;
import com.ticketapp.backend.entity.EventQuestion;
import com.ticketapp.backend.exception.BadRequestException;
import com.ticketapp.backend.exception.ResourceNotFoundException;
import com.ticketapp.backend.repository.EventQuestionRepository;
import com.ticketapp.backend.repository.EventRepository;

@Service
public class EventQuestionService {

    private final EventQuestionRepository questions;
    private final EventRepository events;

    public EventQuestionService(EventQuestionRepository questions, EventRepository events) {
        this.questions = questions;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<QuestionAnswer> list(long eventId) {
        return questions.findByEvent_IdAndAnswerIsNotNullOrderByAskedAtDescIdDesc(eventId)
                .stream()
                .map(q -> new QuestionAnswer(q.getId(), q.getQuestion(), q.getAnswer()))
                .toList();
    }

    @Transactional
    public void ask(long eventId, String userUid, QuestionRequest request) {
        String question = request == null || request.question() == null
                ? ""
                : request.question().strip();

        if (question.isEmpty() || question.length() > 500) {
            throw new BadRequestException("Enter a question of 1 to 500 characters.");
        }

        Event event = events.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found."));

        questions.save(
                new EventQuestion(event, userUid, question, OffsetDateTime.now(ZoneOffset.UTC)));
    }
}
