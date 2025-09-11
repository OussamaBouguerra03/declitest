package com.decliquiz.decliquiz.dto;

import lombok.Data;

@Data
public class ParticipantDTO {
    private Long id;
    private String name;
    private int score;
    private Long sessionId;
}
