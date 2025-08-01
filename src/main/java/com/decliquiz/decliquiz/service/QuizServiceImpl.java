package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.Question;
import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.repository.QuestionRepository;
import com.decliquiz.decliquiz.repository.QuizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class QuizServiceImpl implements QuizService{
    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Override
    public Quiz createQuiz(String title, int questionCount) {
        List<Question> allQuestions = questionRepository.findAll();
        Collections.shuffle(allQuestions);
        List<Question> selectedQuestions = allQuestions.stream()
                .limit(questionCount)
                .toList();

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestions(selectedQuestions);

        return quizRepository.save(quiz);
    }

    @Override
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    @Override
    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }

    @Override
    public void deleteQuizById(Long id) {
        quizRepository.deleteById(id);
    }
}
