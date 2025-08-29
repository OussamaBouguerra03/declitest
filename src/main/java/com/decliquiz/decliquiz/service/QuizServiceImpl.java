package com.decliquiz.decliquiz.service;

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
import java.util.ArrayList;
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
    public Quiz createQuiz(String title) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            InputStream inputStream = new ClassPathResource("openquizzdb_271.json").getInputStream();
            JsonNode rootNode = objectMapper.readTree(inputStream);
            JsonNode niveauxNode = rootNode.path("quizz").path("fr");

            // 🟩 Initialiser liste de question total
            List<Question> allSelectedQuestions = new ArrayList<>();

            // 🟢 Débutant: 7
            allSelectedQuestions.addAll(getRandomQuestionsFromNode(niveauxNode.path("débutant"), 7));

            // 🟡 Confirmé: 5
            allSelectedQuestions.addAll(getRandomQuestionsFromNode(niveauxNode.path("confirmé"), 5));

            // 🔴 Expert: 3
            allSelectedQuestions.addAll(getRandomQuestionsFromNode(niveauxNode.path("expert"), 3));

            // 🔁 Créer quiz
            Quiz quiz = new Quiz();
            quiz.setTitle(title);

            for (Question q : allSelectedQuestions) {
                q.setQuiz(quiz);
            }

            quiz.setQuestions(allSelectedQuestions);
            return quizRepository.save(quiz);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lecture JSON", e);
        }
    }

    // ✅ Methode to get random question from JSON file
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
