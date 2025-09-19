package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.dto.QuizWithCodeDto;
import com.decliquiz.decliquiz.entity.*;
import com.decliquiz.decliquiz.repository.AccessCodeRepository;
import com.decliquiz.decliquiz.repository.QuestionRepository;
import com.decliquiz.decliquiz.repository.QuizRepository;
import com.decliquiz.decliquiz.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    public Quiz saveQuiz(Quiz quiz, Long instructorId) {
        //  instructor
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("Instructor not found"));


        for (Question q : quiz.getQuestions()) {
            q.setQuiz(quiz);
        }

        // 1️⃣ Save quiz (to get ID)
        Quiz savedQuiz = quizRepository.save(quiz);

        // 2️⃣ Generate random 3 letters
        String randomLetters = generateRandomLetters(3);

        // 3️⃣ Build code like "15ABC"
        String code = savedQuiz.getId() + randomLetters;

        AccessCode accessCode = AccessCode.builder()
                .code(code)
                .quiz(savedQuiz)
                .instructeur(instructor)
                .build();

        accessCodeRepository.save(accessCode);

        return savedQuiz;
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


    // ✅ autres méthodes DB
    @Override
    public List<QuizDto> getAllQuizzes() {
        return quizRepository.findAll().stream()
                .map(q -> {
                    String code = accessCodeRepository.findByQuizId(q.getId())
                            .map(ac -> ac.getCode())
                            .orElse(null);

                    return new QuizDto(
                            q.getId(),
                            q.getTitle(),
                            q.getCreatedAt(),
                            q.getLastAccessedAt(),
                            code
                    );
                })
                .toList();
    }

    @Override
    public Optional<QuizWithCodeDto> getQuizById(Long id) {
        Optional<Quiz> optionalQuiz = quizRepository.findById(id);
        optionalQuiz.ifPresent(quiz -> {
            quiz.setLastAccessedAt(LocalDateTime.now());
            quizRepository.save(quiz); // update lastAccessedAt
        });

        return optionalQuiz.map(quiz -> {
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
        return quizRepository.findAllByLastAccessedAtIsNotNullOrderByLastAccessedAtDesc().stream()
                .map(q -> {
                    String code = accessCodeRepository.findByQuizId(q.getId())
                            .map(ac -> ac.getCode())
                            .orElse(null);

                    return new QuizDto(
                            q.getId(),
                            q.getTitle(),
                            q.getCreatedAt(),
                            q.getLastAccessedAt(),
                            code
                    );
                })
                .toList();
    }

    @Override
    public Optional<QuizWithCodeDto> getQuizByAccessCode(String code) {
        Optional<AccessCode> optionalCode = accessCodeRepository.findByCode(code);

        return optionalCode.map(accessCode -> {
            Quiz quiz = accessCode.getQuiz();
            // تحديث lastAccessedAt
            quiz.setLastAccessedAt(LocalDateTime.now());
            quizRepository.save(quiz);

            return new QuizWithCodeDto(
                    quiz.getId(),
                    quiz.getTitle(),
                    quiz.getQuestions(),
                    quiz.getCreatedAt(),
                    quiz.getLastAccessedAt(),
                    accessCode.getCode() // هنا نرجع الكود ك string
            );
        });
    }
}
