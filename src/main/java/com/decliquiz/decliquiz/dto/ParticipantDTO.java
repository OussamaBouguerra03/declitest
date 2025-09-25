package com.decliquiz.decliquiz.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class ParticipantDTO {
    private Long id;
    private String name;
    private int score;
    private Long sessionId; // obligatoire pour créer un participant
}
