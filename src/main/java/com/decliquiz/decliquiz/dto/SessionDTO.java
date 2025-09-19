package com.decliquiz.decliquiz.dto;

import lombok.Data;

import java.util.List;

@Data
public class SessionDTO {
    private Long id;
    private Long quizId;
    private Long instructorId;
    private List<ParticipantDTO> participants;
}
