package com.ticketapp.backend;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/events/{eventId}/questions")
public class EventQuestionController {

    private final JdbcTemplate jdbc;

    public EventQuestionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<QuestionAnswer> list(@PathVariable("eventId") long eventId) {
        return jdbc.query("""
                SELECT id, question, answer
                FROM event_questions
                WHERE event_id = ? AND answer IS NOT NULL
                ORDER BY asked_at DESC, id DESC
                """,
                (row, index) -> new QuestionAnswer(
                        row.getLong("id"),
                        row.getString("question"),
                        row.getString("answer")),
                eventId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void ask(@PathVariable("eventId") long eventId,
                    @AuthenticationPrincipal Jwt user,
                    @RequestBody QuestionRequest request) {
        String question = request.question() == null ? "" : request.question().strip();

        if (question.isEmpty() || question.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a question of 1 to 500 characters.");
        }

        int inserted = jdbc.update("""
                INSERT INTO event_questions (event_id, user_uid, question)
                SELECT id, ?, ? FROM events WHERE id = ?
                """, user.getSubject(), question, eventId);

        if (inserted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found.");
        }
    }

    public record QuestionRequest(String question) {}

    public record QuestionAnswer(long id, String question, String answer) {}
}