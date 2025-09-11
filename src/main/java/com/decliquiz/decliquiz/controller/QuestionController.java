package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.entity.Question;
import com.decliquiz.decliquiz.repository.QuestionRepository;
import com.decliquiz.decliquiz.service.ImageGenerationService;
import com.decliquiz.decliquiz.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
   ImageGenerationService imageGenerationService;

    @PostMapping("/{id}/generate-image")
    public ResponseEntity<Question> generateImageForQuestion(@PathVariable Long id) {
        Optional<Question> questionOpt = questionRepository.findById(id);

        if (questionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Question question = questionOpt.get();

        // Appel au service d’IA
        String prompt = "Illustration simple et éducative pour la question : " + question.getText();
        String imageUrl = imageGenerationService.generateImage(prompt);

        // Mise à jour de la question
        question.setImageUrl(imageUrl);
        questionRepository.save(question);

        return ResponseEntity.ok(question);
    }
    // ➕ Ajouter une question
    @PostMapping
    public ResponseEntity<?> addQuestion(@RequestBody Question question) {
        try {
            Question saved = questionService.addQuestion(question);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'ajout de la question : " + e.getMessage());
        }
    }

    // 🔎 Obtenir toutes les questions
    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        List<Question> questions = questionService.getAllQuestions();
        return ResponseEntity.ok(questions);
    }

    // 🔎 Obtenir une seule question par ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Question avec ID " + id + " non trouvée"));
    }

    // 📝 Modifier une question
    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        try {
            Question updated = questionService.updateQuestion(id, question);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Erreur de mise à jour : " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de la mise à jour : " + e.getMessage());
        }
    }

    // ❌ Supprimer une question
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuestion(@PathVariable Long id) {
        try {
            questionService.deleteQuestion(id);
            return ResponseEntity.ok("Question supprimée avec succès");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    // ➕ Ajouter des questions en bulk
    @PostMapping("/bulk")
    public ResponseEntity<?> addMultipleQuestions(@RequestBody List<Question> questions) {
        try {
            List<Question> savedQuestions = questionService.saveAll(questions);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedQuestions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'ajout multiple : " + e.getMessage());
        }
    }
}