package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    @Autowired
    private QuizService quizService;

    // 🟢 API 1: Get Quiz temporaire
    @GetMapping("/from-json")
    public ResponseEntity<Quiz> getQuizFromJson(@RequestParam String title) {
        Quiz quiz = quizService.buildQuizFromJson(title);
        return ResponseEntity.ok(quiz);
    }

    // 🟢 API 2: Save Quiz dans DB
    @PostMapping("/create")
    public Quiz createQuiz(@RequestBody Quiz quiz) {
        return quizService.saveQuiz(quiz);
    }

    // ✅ GET ALL quizzes
    @GetMapping
    public ResponseEntity<List<QuizDto>> getAllQuizzes() {
        return ResponseEntity.ok(quizService.getAllQuizzes());
    }

    // ✅ GET BY ID

    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        return quizService.getQuizById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        if (quizService.getQuizById(id).isPresent()) {
            quizService.deleteQuizById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    // ✅ GET ALL quizzes sorted by lastAccessedAt
    @GetMapping("/sorted/last-accessed")
    public ResponseEntity<List<QuizDto>> getAllQuizzesSorted() {
        return ResponseEntity.ok(quizService.getAllQuizzesSortedByLastAccessed());
    }
}
