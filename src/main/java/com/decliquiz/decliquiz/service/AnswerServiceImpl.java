package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.AnswerMessage;
import com.decliquiz.decliquiz.entity.*;
import com.decliquiz.decliquiz.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnswerServiceImpl implements AnswerService {

    private final AnswerRepository answerRepository;
    private final ParticipantRepository participantRepository;
    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;

    public AnswerServiceImpl(
            AnswerRepository answerRepository,
            ParticipantRepository participantRepository,
            SessionRepository sessionRepository,
            QuestionRepository questionRepository) {
        this.answerRepository = answerRepository;
        this.participantRepository = participantRepository;
        this.sessionRepository = sessionRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    @Transactional
    public Answer saveAnswer(AnswerMessage message) {
        // 1. Trouver le participant
        Participant participant = findParticipant(message.getPlayerName(), message.getCode());

        // 2. Trouver la session
        Session session = findSession(message.getCode());

        // 3. Trouver la question
        Question question = findQuestion(session, message.getQuestionIndex());

        // 4. Vérifier si le participant a déjà répondu à cette question
        if (answerRepository.existsByParticipantAndQuestion(participant, question)) {
            throw new RuntimeException("Vous avez déjà répondu à cette question");
        }

        // 5. Calculer les points
        int points = calculatePoints(message, question);

        // 6. Mettre à jour le score du participant
        participant.setScore(participant.getScore() + points);
        Participant savedParticipant = participantRepository.save(participant);

        // 7. Créer et sauvegarder la réponse avec les points de cette question
        Answer answer = Answer.builder()
                .answer(message.getAnswer())
                .questionIndex(message.getQuestionIndex())
                .participant(savedParticipant)
                .session(session)
                .question(question)
                .points(points) // Stocker les points de cette question
                .build();

        return answerRepository.save(answer);
    }

    @Override
    public List<Answer> getAnswersByQuestion(String quizCode, Integer questionIndex) {
        return answerRepository.findBySession_AccessCodeAndQuestionIndex(quizCode, questionIndex);
    }

    // ========== MÉTHODES PRIVÉES UTILITAIRES ==========

    /**
     * Trouve un participant par son nom et le code de session
     */
    private Participant findParticipant(String playerName, String accessCode) {
        return participantRepository
                .findByNameAndSession_AccessCode(playerName, accessCode)
                .orElseThrow(() -> new RuntimeException(
                        "Participant '" + playerName + "' introuvable dans la session " + accessCode
                ));
    }

    /**
     * Trouve une session active par son code d'accès
     */
    private Session findSession(String accessCode) {
        Session session = sessionRepository
                .findByAccessCode(accessCode)
                .orElseThrow(() -> new RuntimeException(
                        "Session introuvable avec le code : " + accessCode
                ));

        // Vérifier que la session est active
        if (!session.isActive()) {
            throw new RuntimeException("La session n'est plus active");
        }

        return session;
    }

    /**
     * Trouve une question par son index dans le quiz
     */
    private Question findQuestion(Session session, Integer questionIndex) {
        if (questionIndex == null) {
            throw new IllegalArgumentException("L'index de la question ne peut pas être null");
        }

        if (session.getQuiz() == null || session.getQuiz().getQuestions().isEmpty()) {
            throw new RuntimeException("Aucune question disponible pour ce quiz");
        }

        List<Question> questions = session.getQuiz().getQuestions();

        if (questionIndex < 0 || questionIndex >= questions.size()) {
            throw new RuntimeException(
                    "Index de question invalide : " + questionIndex +
                            " (max: " + (questions.size() - 1) + ")"
            );
        }

        return questions.get(questionIndex);
    }

    /**
     * Calcule les points en fonction du temps restant et de la réponse
     */
    /**
     * Calcule les points en fonction du temps restant et de la réponse
     */
    private int calculatePoints(AnswerMessage message, Question question) {
        // Si la réponse est incorrecte, 0 points
        if (!message.getAnswer().equals(question.getCorrectAnswer())) {
            return 0;
        }

        int timeLeft = (message.getTimeLeft() != null) ? message.getTimeLeft() : 0;

        // ✅ Fixer le score max à 100 points
        int maxPoints = 100;

        // Calcul basé sur le temps restant
        if (timeLeft >= 25) return maxPoints;
        if (timeLeft >= 20) return (int) (maxPoints * 0.79);
        if (timeLeft >= 15) return (int) (maxPoints * 0.59);
        if (timeLeft >= 10) return (int) (maxPoints * 0.39);
        if (timeLeft >= 5)  return (int) (maxPoints * 0.19);
        if (timeLeft >= 1)  return (int) (maxPoints * 0.09);

        return 0;
    }

}