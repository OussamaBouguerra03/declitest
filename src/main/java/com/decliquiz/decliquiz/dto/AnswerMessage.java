package com.decliquiz.decliquiz.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AnswerMessage {
    private String code;       // code du quiz / session
    private String playerName; // nom du participant
    private String answer;     // réponse choisie
    private Integer questionIndex;
    private Integer timeLeft;
}
