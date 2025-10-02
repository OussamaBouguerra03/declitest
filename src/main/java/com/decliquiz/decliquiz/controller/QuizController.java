package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.QuizDto;
import com.decliquiz.decliquiz.dto.QuizResponseDTO;
import com.decliquiz.decliquiz.dto.QuizWithCodeDto;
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

    // 🟢 API 1: Build quiz depuis JSON (non sauvegardé)
    @GetMapping("/from-json")
    public ResponseEntity<Quiz> getQuizFromJson(@RequestParam String title) {
        Quiz quiz = quizService.buildQuizFromJson(title);
        return ResponseEntity.ok(quiz);
    }

    // 🟢 API 2: Save Quiz dans DB (DTO avec instructorId)
    @PostMapping("/create")
    public ResponseEntity<QuizResponseDTO> createQuiz(
            @RequestBody QuizDto quizDto,
            @RequestParam Long instructorId) {

        quizDto.setInstructorId(instructorId);
        Quiz savedQuiz = quizService.saveQuiz(quizDto);

        QuizResponseDTO dto = new QuizResponseDTO();
        dto.setId(savedQuiz.getId());
        dto.setTitle(savedQuiz.getTitle());
        dto.setAccessCodes(
                savedQuiz.getAccessCodes()
                        .stream()
                        .map(ac -> ac.getCode())
                        .toList()
        );

        return ResponseEntity.ok(dto);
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
    @PostMapping("/reset/{sessionId}")
    public ResponseEntity<Void> resetQuiz(@PathVariable Long sessionId) {
        quizService.resetQuiz(sessionId);
        return ResponseEntity.ok().build();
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

    // ✅ GET quiz by code
    @GetMapping("/by-code/{code}")
    public ResponseEntity<QuizWithCodeDto> getQuizByCode(@PathVariable String code) {
        return quizService.getQuizByAccessCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
