package com.jai.result_service.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class QuizResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String eventId;

    private Integer quizId;
    private Integer score;
    private Integer totalQuestions;
    private Instant submittedAt;

    public QuizResult() {
    }

    public QuizResult(String eventId, Integer quizId, Integer score, Integer totalQuestions, Instant submittedAt) {
        this.eventId = eventId;
        this.quizId = quizId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.submittedAt = submittedAt;
    }

    public Integer getId() { return id; }
    public String getEventId() { return eventId; }
    public Integer getQuizId() { return quizId; }
    public Integer getScore() { return score; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public Instant getSubmittedAt() { return submittedAt; }
}