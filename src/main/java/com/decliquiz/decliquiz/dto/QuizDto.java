package com.decliquiz.decliquiz.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuizDto {
    private Long id;
    private String title;
    private LocalDateTime createdAt;
    private LocalDateTime lastAccessedAt;
    private String accessCode;
    private Long instructorId;
    private List<QuestionDto> questions; // ✅ utiliser QuestionDto ici
    public QuizDto(Long id, String title, LocalDateTime createdAt, LocalDateTime lastAccessedAt, String accessCode, Long instructorId) {
        this.id = id;
        this.title = title;
        this.createdAt = createdAt;
        this.lastAccessedAt = lastAccessedAt;
        this.accessCode = accessCode;
        this.instructorId = instructorId;
    }
}
