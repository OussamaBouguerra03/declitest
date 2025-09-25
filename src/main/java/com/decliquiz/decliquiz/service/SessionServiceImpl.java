package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.AccessCode;
import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.entity.Session;
import com.decliquiz.decliquiz.entity.User;
import com.decliquiz.decliquiz.repository.AccessCodeRepository;
import com.decliquiz.decliquiz.repository.QuizRepository;
import com.decliquiz.decliquiz.repository.SessionRepository;
import com.decliquiz.decliquiz.repository.UserRepository;
import com.decliquiz.decliquiz.entity.*;
import com.decliquiz.decliquiz.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
    @Autowired
    private ParticipantRepository participantRepository;
    @Override
    @Transactional
    public Session startSession(String accessCode, Long instructorId) {
        AccessCode accessCodeEntity = accessCodeRepository.findByCode(accessCode)
                .orElseThrow(() -> new RuntimeException("Access code not found: " + accessCode));

        Quiz quiz = accessCodeEntity.getQuiz();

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
        AccessCode accessCodeEntity = accessCodeRepository.findByCode(accessCode)
                .orElseThrow(() -> new RuntimeException("Access code not found: " + accessCode));

        Quiz quiz = accessCodeEntity.getQuiz();

        return sessionRepository.findByQuizIdAndActiveTrue(quiz.getId())
                .orElseThrow(() -> new RuntimeException("No active session found for this quiz"));
    }

    @Override
    public Session saveSession(Session session) {
        return sessionRepository.save(session);
    }
    @Override
    public Participant addParticipantToSession(String accessCode, String name, String avatar) {

        // Récupération de la session
        Session session = sessionRepository.findByAccessCode(accessCode)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Création du participant
        Participant participant = new Participant();
        participant.setName(name);
        participant.setAvatar(avatar);
        participant.setScore(0);
        participant.setSession(session);

        // Sauvegarde du participant
        participantRepository.save(participant);

        // Ajout à la liste de participants de la session
        if (session.getParticipants() == null) {
            session.setParticipants(new ArrayList<>());
        }
        session.getParticipants().add(participant);

        return participant;
    }

}