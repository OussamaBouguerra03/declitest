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
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        List<Participant> participants = new ArrayList<>(session.getParticipants());
        if (!participants.isEmpty()) {
            answerRepository.deleteAllByParticipantIn(participants); // ✅ Utilise answerRepository
            participantRepository.deleteAll(participants);
        }

        session.getParticipants().clear();
        session.setCurrentSlide(0);
        session.setStartedAt(LocalDateTime.now());
        session.setActive(true);
        sessionRepository.save(session);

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
                    // On récupère l'AccessCode du quiz (1 seul par quiz maintenant)
                    String code = q.getAccessCode() != null ? q.getAccessCode().getCode() : null;

                    // On récupère l'ID de l'instructeur associé à l'AccessCode, si présent
                    Long instructorId = (q.getAccessCode() != null && q.getAccessCode().getInstructeur() != null)
                            ? q.getAccessCode().getInstructeur().getId()
                            : null;

                    // On construit le DTO du quiz avec les informations nécessaires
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
            // On récupère le code unique de l'AccessCode
            String code = (quiz.getAccessCode() != null) ? quiz.getAccessCode().getCode() : null;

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
        // On récupère tous les quizzes qui ont été accédés, triés par date décroissante
        return quizRepository.findAllByLastAccessedAtIsNotNullOrderByLastAccessedAtDesc().stream()
                .map(q -> {
                    // On récupère le code unique de l'AccessCode (One-to-One)
                    String code = (q.getAccessCode() != null) ? q.getAccessCode().getCode() : null;

                    // On récupère l'id de l'instructeur lié à cet AccessCode
                    Long instructorId = (q.getAccessCode() != null && q.getAccessCode().getInstructeur() != null)
                            ? q.getAccessCode().getInstructeur().getId()
                            : null;

                    // On crée le DTO pour renvoyer les infos du quiz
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
