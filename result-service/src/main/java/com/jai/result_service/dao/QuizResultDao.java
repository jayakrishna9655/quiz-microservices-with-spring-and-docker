package com.jai.result_service.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jai.result_service.model.QuizResult;

public interface QuizResultDao extends JpaRepository<QuizResult, Integer> {

    boolean existsByEventId(String eventId);

    List<QuizResult> findByQuizId(Integer quizId);
}