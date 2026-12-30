package com.jai.result_service.event;

import java.time.Instant;

public record QuizSubmittedEvent(
        String eventId,
        Integer quizId,
        Integer score,
        Integer totalQuestions,
        Instant submittedAt) {
}