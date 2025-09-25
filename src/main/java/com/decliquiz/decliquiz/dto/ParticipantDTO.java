package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Participant;
import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class ParticipantDTO {
    private Long id;
    private String name;
    private int score;
    private Long sessionId; // obligatoire pour créer un participant
    private Long sessionId;
    private String avatar;
    public ParticipantDTO(Long id, String name, int score, String avatar) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.avatar = avatar;
    }
    public ParticipantDTO(Participant participant) {
        this.id = participant.getId();
        this.name = participant.getName();
        this.score = participant.getScore();
        this.avatar = participant.getAvatar();
        this.sessionId = participant.getSession() != null ? participant.getSession().getId() : null;
    }
}
