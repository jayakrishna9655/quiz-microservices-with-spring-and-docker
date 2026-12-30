package com.jai.result_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.jai.result_service.dao.QuizResultDao;
import com.jai.result_service.event.QuizSubmittedEvent;
import com.jai.result_service.model.QuizResult;

@Service
public class QuizResultListener {

    @Autowired
    QuizResultDao quizResultDao;

    @KafkaListener(topics = "quiz-submitted", groupId = "result-service")
    public void saveResult(QuizSubmittedEvent event) {
        if (quizResultDao.existsByEventId(event.eventId())) {
            System.out.println("Already saved, skipping: " + event.eventId());
            return;
        }
        quizResultDao.save(new QuizResult(event.eventId(), event.quizId(), event.score(),
                event.totalQuestions(), event.submittedAt()));
        System.out.println("Saved result for quiz " + event.quizId() + ", score " + event.score());
    }
}