package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.ParticipantDTO;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.service.ParticipantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/participants")
public class ParticipantController {

    private final ParticipantService participantService;

    public ParticipantController(ParticipantService participantService) {
        this.participantService = participantService;
    }

    @PostMapping("/join")
    public ResponseEntity<ParticipantDTO> joinSession(@RequestBody ParticipantDTO dto) {
        Participant participant = participantService.addParticipant(dto.getName(), dto.getSessionId());

        ParticipantDTO response = new ParticipantDTO(
                participant.getId(),
                participant.getName(),
                participant.getScore(),
                participant.getSession().getId().toString()
                participant.getSession().getId(),
                participant.getAvatar()
        );

        return ResponseEntity.ok(response);
    }
}