package com.jai.result_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jai.result_service.dao.QuizResultDao;
import com.jai.result_service.model.QuizResult;

@RestController
@RequestMapping("result")
public class ResultController {

    @Autowired
    QuizResultDao quizResultDao;

    @GetMapping("quiz/{quizId}")
    public ResponseEntity<List<QuizResult>> getResults(@PathVariable Integer quizId) {
        return ResponseEntity.ok(quizResultDao.findByQuizId(quizId));
    }
}