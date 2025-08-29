package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Quiz;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface QuizService {
    Quiz createQuiz(String title);
    List<Quiz> getAllQuizzes();

    Optional<Quiz> getQuizById(Long id);

    void deleteQuizById(Long id);

}
