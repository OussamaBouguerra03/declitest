package com.decliquiz.decliquiz.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@AllArgsConstructor
@Data
public class ParticipantDTO {
    private Long id;
    private String name;
    private int score;
    private Long sessionId;


    public ParticipantDTO(Long id, String name, int score) {
    }
}
