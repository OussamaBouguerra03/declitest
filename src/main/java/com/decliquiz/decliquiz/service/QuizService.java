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

    Quiz saveQuiz(QuizDto quizDto);        // API 2

    List<QuizDto> getAllQuizzes();         // Retourne une liste de quiz avec le premier code

    Optional<QuizWithCodeDto> getQuizById(Long id); // Retourne le quiz avec le premier code

    List<QuizDto> getAllQuizzesSortedByLastAccessed();

    void deleteQuizById(Long id);

    Optional<QuizWithCodeDto> getQuizByAccessCode(String code); // Retourne le quiz par code
    void resetQuiz(Long sessionId);

}
