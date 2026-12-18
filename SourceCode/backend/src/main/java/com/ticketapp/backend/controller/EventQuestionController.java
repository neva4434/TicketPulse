package com.ticketapp.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ticketapp.backend.dto.EventQuestionDto.QuestionAnswer;
import com.ticketapp.backend.dto.EventQuestionDto.QuestionRequest;
import com.ticketapp.backend.service.EventQuestionService;

@RestController
@RequestMapping("/api/events/{eventId}/questions")
public class EventQuestionController {

    private final EventQuestionService service;

    public EventQuestionController(EventQuestionService service) {
        this.service = service;
    }

    @GetMapping
    public List<QuestionAnswer> list(@PathVariable("eventId") long eventId) {
        return service.list(eventId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void ask(
            @PathVariable("eventId") long eventId,
            @AuthenticationPrincipal Jwt user,
            @RequestBody QuestionRequest request) {
        service.ask(eventId, user.getSubject(), request);
    }
}
