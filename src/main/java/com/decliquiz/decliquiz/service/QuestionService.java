package com.decliquiz.decliquiz.service;


import com.decliquiz.decliquiz.entity.Question;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service

public interface QuestionService {
    Question addQuestion(Question question);
    List<Question> getAllQuestions();
    Optional<Question> getQuestionById(Long id);
    Question updateQuestion(Long id, Question updatedQuestion);
    void deleteQuestion(Long id);

    List<Question> saveAll(List<Question> questions);
}
