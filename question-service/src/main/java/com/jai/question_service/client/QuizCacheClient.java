package com.jai.question_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;

@FeignClient("QUIZ-SERVICE")
public interface QuizCacheClient {

    @DeleteMapping("quiz/cache")
    void clearQuizCache();
}