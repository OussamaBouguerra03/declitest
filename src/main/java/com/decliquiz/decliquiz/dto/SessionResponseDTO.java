package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Participant;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SessionResponseDTO {
    private Long id;
    private String accessCode;
    private boolean active;
    private Long quizId;
    private String quizTitle;
    private int currentSlide;
    private Long instructorId;
    private String instructorName;
    private LocalDateTime startedAt;
    private List<SessionParticipantDTO> participants;
}
