package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.entity.Question;
import com.decliquiz.decliquiz.entity.QuestionType;
import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.repository.QuestionRepository;
import com.decliquiz.decliquiz.repository.QuizRepository;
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
    public Quiz saveQuiz(Quiz quiz) {
        for (Question q : quiz.getQuestions()) {
            q.setQuiz(quiz);
        }
        return quizRepository.save(quiz);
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
                .map(q -> new QuizDto(
                        q.getId(),
                        q.getTitle(),
                        q.getCreatedAt(),
                        q.getLastAccessedAt()
                ))
                .toList();
    }

    @Override
    public Optional<Quiz> getQuizById(Long id) {
        Optional<Quiz> optionalQuiz = quizRepository.findById(id);
        optionalQuiz.ifPresent(quiz -> {
            quiz.setLastAccessedAt(LocalDateTime.now());
            quizRepository.save(quiz); // update lastAccessedAt
        });
        return optionalQuiz;
    }


        @Override
    public void deleteQuizById(Long id) {
        quizRepository.deleteById(id);
    }
    @Override
    public List<QuizDto> getAllQuizzesSortedByLastAccessed() {
        return quizRepository.findAllByLastAccessedAtIsNotNullOrderByLastAccessedAtDesc().stream()
                .map(q -> new QuizDto(
                        q.getId(),
                        q.getTitle(),
                        q.getCreatedAt(),
                        q.getLastAccessedAt()
                ))
                .toList();
    }
}
