package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.dto.QuizWithCodeDto;
import com.decliquiz.decliquiz.entity.Quiz;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface QuizService {
    Quiz buildQuizFromJson(String title);  // API 1
    Quiz saveQuiz(Quiz quiz, Long instructorId);
    List<QuizDto> getAllQuizzes();

    Optional<QuizWithCodeDto> getQuizById(Long id);

    List<QuizDto> getAllQuizzesSortedByLastAccessed();

    void deleteQuizById(Long id);

    Optional<QuizWithCodeDto> getQuizByAccessCode(String code);

}
