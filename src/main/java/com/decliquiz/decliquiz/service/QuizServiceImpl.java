package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.QuestionDto;
import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.dto.QuizWithCodeDto;
import com.decliquiz.decliquiz.dto.QuizWithQuestionsDto;
import com.decliquiz.decliquiz.entity.*;
import com.decliquiz.decliquiz.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class QuizServiceImpl implements QuizService {
    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private AccessCodeRepository accessCodeRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AnswerRepository answerRepository;
    @Autowired
    private ParticipantRepository participantRepository;
    @Autowired
    private SessionRepository sessionRepository;
    // 🟢 API 1: Build quiz depuis JSON (NON sauvegardé)
    @Override
    public Quiz buildQuizFromJson(String title) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            InputStream inputStream = new ClassPathResource("openquizzdb_271.json").getInputStream();
            JsonNode rootNode = objectMapper.readTree(inputStream);
            JsonNode niveauxNode = rootNode.path("quizz").path("fr");

            List<Question> allSelectedQuestions = new ArrayList<>();
            allSelectedQuestions.addAll(getRandomQuestionsFromNode(niveauxNode.path("débutant"), 7));
            allSelectedQuestions.addAll(getRandomQuestionsFromNode(niveauxNode.path("confirmé"), 5));
            allSelectedQuestions.addAll(getRandomQuestionsFromNode(niveauxNode.path("expert"), 3));

            Quiz quiz = new Quiz();
            quiz.setTitle(title);
            quiz.setQuestions(allSelectedQuestions);

            return quiz;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lecture JSON", e);
        }
    }

    // 🟢 API 2: Save Quiz dans DB
    @Override
    public Quiz saveQuiz(QuizDto quizDto) {
        User instructor = userRepository.findById(quizDto.getInstructorId())
                .orElseThrow(() -> new RuntimeException("Instructor not found"));

        Quiz quiz = new Quiz();
        quiz.setTitle(quizDto.getTitle());
        quiz.setCreatedAt(LocalDateTime.now());
        quiz.setLastAccessedAt(LocalDateTime.now());

        // Transformer QuestionDto en Question et lier au quiz
        List<Question> questions = new ArrayList<>();
        if (quizDto.getQuestions() != null) {
            for (QuestionDto qDto : quizDto.getQuestions()) {
                Question q = new Question();
                q.setText(qDto.getText());
                q.setType(qDto.getType());
                q.setOptions(qDto.getOptions());
                q.setCorrectAnswer(qDto.getCorrectAnswer());
                q.setDurationSeconds(qDto.getDurationSeconds());
                q.setMaxPoints(qDto.getMaxPoints());

                q.setQuiz(quiz); // lien bidirectionnel
                questions.add(q);
            }
        }
        quiz.setQuestions(questions);

        Quiz savedQuiz = quizRepository.save(quiz);

        String code = savedQuiz.getId() + generateRandomLetters(3);
        AccessCode accessCode = new AccessCode();
        accessCode.setCode(code);
        accessCode.setQuiz(savedQuiz);
        accessCode.setInstructeur(instructor);

        accessCodeRepository.save(accessCode);
        savedQuiz.getAccessCodes().add(accessCode);

        return quizRepository.save(savedQuiz);
    }



    private String generateRandomLetters(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }

    @Transactional
    public void resetQuiz(Long sessionId) {
        // 1. Récupérer la session
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        // 2. Supprimer toutes les réponses de tous les participants
        for (Participant p : session.getParticipants()) {
            answerRepository.deleteAllByParticipant(p);
        }

        // 3. Supprimer les participants eux-mêmes
        participantRepository.deleteAll(session.getParticipants()); // supprime de la base

        // 4. Réinitialiser la session
        session.getParticipants().clear(); // pour être cohérent côté objet
        session.setCurrentSlide(0);
        session.setStartedAt(LocalDateTime.now());
        session.setActive(true);
        sessionRepository.save(session);

        // 5. Mettre à jour le quiz lié
        Quiz quiz = session.getQuiz();
        if (quiz != null) {
            quiz.setLastAccessedAt(LocalDateTime.now());
            quizRepository.save(quiz);
        }
    }



    // ✅ Get random questions
    private List<Question> getRandomQuestionsFromNode(JsonNode questionsNode, int count) {
        List<Question> questionList = new ArrayList<>();

        for (JsonNode qNode : questionsNode) {
            Question q = new Question();
            q.setText(qNode.get("question").asText());
            q.setType(QuestionType.MCQ);
            q.setOptions(new ArrayList<>());

            for (JsonNode optionNode : qNode.get("propositions")) {
                q.getOptions().add(optionNode.asText());
            }

            q.setCorrectAnswer(qNode.get("réponse").asText());
            q.setDurationSeconds(30);
            q.setMaxPoints(1);

            questionList.add(q);
        }

        Collections.shuffle(questionList);
        return questionList.stream().limit(count).toList();
    }


    @Override
    public List<QuizDto> getAllQuizzes() {
        return quizRepository.findAll().stream()
                .map(q -> {
                    // On récupère le premier code (ou null s'il n'y en a pas)
                    String code = q.getAccessCodes().isEmpty() ? null : q.getAccessCodes().get(0).getCode();

                    // Récupérer l'instructeur du premier code
                    Long instructorId = (q.getAccessCodes().isEmpty() || q.getAccessCodes().get(0).getInstructeur() == null)
                            ? null
                            : q.getAccessCodes().get(0).getInstructeur().getId();

                    return new QuizDto(
                            q.getId(),
                            q.getTitle(),
                            q.getCreatedAt(),
                            q.getLastAccessedAt(),
                            code,
                            instructorId
                    );
                })
                .toList();
    }

    @Override
    public Optional<QuizWithCodeDto> getQuizById(Long id) {
        Optional<Quiz> optionalQuiz = quizRepository.findById(id);
        optionalQuiz.ifPresent(quiz -> {
            quiz.setLastAccessedAt(LocalDateTime.now());
            quizRepository.save(quiz);
        });

        return optionalQuiz.map(quiz -> {
            // On renvoie le premier code pour compatibilité
            String code = quiz.getAccessCodes().isEmpty() ? null : quiz.getAccessCodes().get(0).getCode();
            return new QuizWithCodeDto(
                    quiz.getId(),
                    quiz.getTitle(),
                    quiz.getQuestions(),
                    quiz.getCreatedAt(),
                    quiz.getLastAccessedAt(),
                    code
            );
        });
    }
    @Override
    public void deleteQuizById(Long id) {
        quizRepository.deleteById(id);
    }

    @Override
    public List<QuizDto> getAllQuizzesSortedByLastAccessed() {
        return quizRepository.findAllByLastAccessedAtIsNotNullOrderByLastAccessedAtDesc().stream()
                .map(q -> {
                    String code = q.getAccessCodes().isEmpty() ? null : q.getAccessCodes().get(0).getCode();
                    Long instructorId = (q.getAccessCodes().isEmpty() || q.getAccessCodes().get(0).getInstructeur() == null)
                            ? null
                            : q.getAccessCodes().get(0).getInstructeur().getId();

                    return new QuizDto(
                            q.getId(),
                            q.getTitle(),
                            q.getCreatedAt(),
                            q.getLastAccessedAt(),
                            code,
                            instructorId
                    );
                })
                .toList();
    }

    @Override
    public Optional<QuizWithCodeDto> getQuizByAccessCode(String code) {
        Optional<AccessCode> optionalCode = accessCodeRepository.findByCode(code);

        return optionalCode.map(accessCode -> {
            Quiz quiz = accessCode.getQuiz();
            quiz.setLastAccessedAt(LocalDateTime.now());
            quizRepository.save(quiz);

            return new QuizWithCodeDto(
                    quiz.getId(),
                    quiz.getTitle(),
                    quiz.getQuestions(),
                    quiz.getCreatedAt(),
                    quiz.getLastAccessedAt(),
                    accessCode.getCode()
            );
        });
    }

}
