package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.AccessCode;
import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.entity.Session;
import com.decliquiz.decliquiz.entity.User;
import com.decliquiz.decliquiz.repository.AccessCodeRepository;
import com.decliquiz.decliquiz.repository.QuizRepository;
import com.decliquiz.decliquiz.repository.SessionRepository;
import com.decliquiz.decliquiz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SessionServiceImpl implements SessionService {

    @Autowired
    private  SessionRepository sessionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AccessCodeRepository accessCodeRepository;
    @Override
    public Session startSession(String accessCode, Long instructorId) {
        Quiz quiz = quizRepository.findByAccessCode_Code(accessCode)
                .orElseThrow(() -> new RuntimeException("Quiz not found with code " + accessCode));

        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("Instructor not found"));


        Optional<Session> existing = sessionRepository.findByQuizIdAndActiveTrue(quiz.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Session session = Session.builder()
                .quiz(quiz)
                .instructor(instructor)
                .active(true)
                .currentSlide(0)
                .accessCode(accessCode)
                .build();

        return sessionRepository.save(session);
    }
    @Override
    public Session getSessionByAccessCode(String accessCode) {
        Quiz quiz = quizRepository.findByAccessCode_Code(accessCode)
                .orElseThrow(() -> new RuntimeException("Quiz not found with code " + accessCode));

        Optional<Session> existing = sessionRepository.findByQuizIdAndActiveTrue(quiz.getId());
        if (existing.isPresent()) {
            return existing.get();
        } else {
            throw new RuntimeException("No active session found for this quiz");
        }
    }
    @Override
    public Session saveSession(Session session) {
        return sessionRepository.save(session);
    }
}