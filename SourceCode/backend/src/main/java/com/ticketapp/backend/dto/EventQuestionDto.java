package com.ticketapp.backend.dto;

public final class EventQuestionDto {
    private EventQuestionDto() {}

    public record QuestionRequest(String question) {}

    public record QuestionAnswer(long id, String question, String answer) {}
}
