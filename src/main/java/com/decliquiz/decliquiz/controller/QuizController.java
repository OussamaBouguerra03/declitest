package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.dto.QuizWithCodeDto;
import com.decliquiz.decliquiz.entity.AccessCode;
import com.decliquiz.decliquiz.entity.Quiz;
import com.decliquiz.decliquiz.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
    public Quiz createQuiz(@RequestBody Quiz quiz,
                           @RequestParam Long instructorId) {
        return quizService.saveQuiz(quiz, instructorId);
    }

    // ✅ GET ALL quizzes
    @GetMapping
    public ResponseEntity<List<QuizDto>> getAllQuizzes() {
        return ResponseEntity.ok(quizService.getAllQuizzes());
    }

    // ✅ GET BY ID

    @GetMapping("/{id}")
    public ResponseEntity<QuizWithCodeDto> getQuizById(@PathVariable Long id) {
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
    @GetMapping("/by-code/{code}")
    public ResponseEntity<QuizWithCodeDto> getQuizByCode(@PathVariable String code) {
        return quizService.getQuizByAccessCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
