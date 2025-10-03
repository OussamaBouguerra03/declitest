package com.decliquiz.decliquiz.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AnswerDTO {
    private String playerName;
    private Integer questionIndex;
    private String answer;
    private Integer questionPoints; // points pour CETTE question
    private Integer totalScore;     // ✅ score cumulé du participant
}
