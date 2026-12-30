package com.jai.quiz_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.jai.quiz_service.controller.quizInterface;
import com.jai.quiz_service.dao.QuizDao;
import com.jai.quiz_service.event.QuizEventPublisher;
import com.jai.quiz_service.model.QuestionWrapper;
import com.jai.quiz_service.model.Quiz;
import com.jai.quiz_service.model.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    QuizDao quizDao;
    
    @Autowired
    quizInterface quizinterface;

    @Autowired
    QuizEventPublisher quizEventPublisher;

    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

        List<Integer> questions = quizinterface.getQuestionsForQuiz(category, numQ).getBody();

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
        quizDao.save(quiz);

        return new ResponseEntity<>("Success", HttpStatus.CREATED);

    }

    @Cacheable("quizzes")
    public List<QuestionWrapper> getQuizQuestions(Integer id) {
        Quiz quiz = quizDao.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));
        List<Integer> questionId = new ArrayList<>(quiz.getQuestionIds());
        return quizinterface.getQuestionsFromId(questionId).getBody();
    }

    @CacheEvict(cacheNames = "quizzes", allEntries = true)
    public void clearQuizCache() {
    }

    public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {

        Quiz quiz = quizDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found"));

        Integer score = quizinterface.getScore(responses).getBody();

        quizEventPublisher.publishQuizSubmitted(id, score, quiz.getQuestionIds().size());

        return ResponseEntity.ok(score);
    }
}
