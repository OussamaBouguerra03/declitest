package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionDto {
    private String text;
    private QuestionType type;
    private List<String> options;
    private String correctAnswer;
    private int durationSeconds;
    private int maxPoints;
    private String imageUrl;
}