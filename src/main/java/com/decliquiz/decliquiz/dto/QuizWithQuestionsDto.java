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
public class QuizWithQuestionsDto {
    private Long id;
    private String title;
    private LocalDateTime dateCreate;
    private List<Question> questions;
}
