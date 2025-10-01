package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.AnswerMessage;
import com.decliquiz.decliquiz.entity.*;
import com.decliquiz.decliquiz.repository.*;
import com.decliquiz.decliquiz.service.AnswerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerServiceImpl implements AnswerService {

    private final AnswerRepository answerRepository;
    private final ParticipantRepository participantRepository;
    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;

    public AnswerServiceImpl(AnswerRepository answerRepository,
                             ParticipantRepository participantRepository,
                             SessionRepository sessionRepository,
                             QuestionRepository questionRepository) {
        this.answerRepository = answerRepository;
        this.participantRepository = participantRepository;
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    public Answer saveAnswer(AnswerMessage message) {
        Participant participant = participantRepository
                .findByNameAndSession_AccessCode(message.getPlayerName(), message.getCode())
                .orElseThrow(() -> new RuntimeException("Participant introuvable"));

        Session session = sessionRepository.findByAccessCode(message.getCode())
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        // Récupérer la question depuis la liste du quiz
        Question question = null;
        if (message.getQuestionIndex() != null) {
            if (session.getQuiz() == null || session.getQuiz().getQuestions().isEmpty()) {
                throw new RuntimeException("Quiz ou questions introuvables pour cette session");
            }
            if (message.getQuestionIndex() < 0 || message.getQuestionIndex() >= session.getQuiz().getQuestions().size()) {
                throw new RuntimeException("Index de question invalide");
            }
            question = session.getQuiz().getQuestions().get(message.getQuestionIndex());
        }

        int points = 0;
        if (question != null && message.getAnswer().equals(question.getCorrectAnswer())) {
            points = question.getMaxPoints(); // ou un score fixe
        }

        participant.setScore(participant.getScore() + points);
        participantRepository.save(participant);

        Answer answer = Answer.builder()
                .answer(message.getAnswer())
                .questionIndex(message.getQuestionIndex())
                .participant(participant)
                .session(session)
                .question(question)
                .build();

        return answerRepository.save(answer);
    }
    @Override
    public List<Answer> getAnswersByQuestion(String quizCode, Integer questionIndex) {
        return answerRepository.findBySession_AccessCodeAndQuestionIndex(quizCode, questionIndex);
    }

}
