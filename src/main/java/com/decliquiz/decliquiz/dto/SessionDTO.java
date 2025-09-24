package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Session;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class SessionDTO {
    private Long id;
    private String accessCode;
    private int currentSlide;
    private boolean active;
    private Long instructorId;
    private String instructorName;
    private List<ParticipantDTO> participants;

    public SessionDTO(Session s) {
        this.id = s.getId();
        this.accessCode = s.getAccessCode();
        this.currentSlide = s.getCurrentSlide();
        this.active = s.isActive();
        this.instructorId = s.getInstructor().getId();
        this.instructorName = s.getInstructor().getName();
        this.participants = s.getParticipants() != null
                ? s.getParticipants().stream().map(ParticipantDTO::new).toList()
                : new ArrayList<>();
    }
}
