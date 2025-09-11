package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Question;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuizWithCodeDto {
    private Long id;
    private String title;
    private List<Question> questions;
    private LocalDateTime createdAt;
    private LocalDateTime lastAccessedAt;
    private String accessCode;
}