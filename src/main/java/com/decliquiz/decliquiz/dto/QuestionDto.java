package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Answer;
import com.decliquiz.decliquiz.entity.QuestionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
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

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Answer> answers = new ArrayList<>();


}