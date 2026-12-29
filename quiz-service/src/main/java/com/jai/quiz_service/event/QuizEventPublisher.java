package com.jai.quiz_service.event;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class QuizEventPublisher {

    @Autowired
    KafkaTemplate<String, Object> kafkaTemplate;

    public void publishQuizSubmitted(Integer quizId, Integer score, Integer totalQuestions) {
        QuizSubmittedEvent event = new QuizSubmittedEvent(
                UUID.randomUUID().toString(), quizId, score, totalQuestions, Instant.now());
        try {
            kafkaTemplate.send("quiz-submitted", quizId.toString(), event)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            System.out.println("Quiz result was not sent to Kafka: " + error.getMessage());
                        }
                    });
        } catch (Exception e) {
            System.out.println("Quiz result was not sent to Kafka: " + e.getMessage());
        }
    }
}