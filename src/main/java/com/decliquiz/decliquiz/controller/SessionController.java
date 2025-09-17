package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.ParticipantDTO;
import com.decliquiz.decliquiz.dto.SessionResponseDTO;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Session;
import com.decliquiz.decliquiz.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    @Autowired
    private SessionService sessionService;

    @GetMapping("/start")
    public ResponseEntity<SessionResponseDTO> startSession(
            @RequestParam String code,
            @RequestParam Long instructorId) {

        Session session = sessionService.startSession(code, instructorId);

        SessionResponseDTO dto = new SessionResponseDTO();
        dto.setId(session.getId());
        dto.setActive(session.isActive());
        dto.setStartedAt(session.getStartedAt());
        dto.setAccessCode(session.getQuiz() != null && session.getQuiz().getAccessCode() != null
                ? session.getQuiz().getAccessCode().getCode() : null);

        if (session.getQuiz() != null) {
            dto.setQuizId(session.getQuiz().getId());
            dto.setQuizTitle(session.getQuiz().getTitle());
        }

        if (session.getInstructor() != null) {
            dto.setInstructorId(session.getInstructor().getId());
            dto.setInstructorName(session.getInstructor().getName());
        }

        if (session.getParticipants() != null) {
            dto.setParticipants(
                    session.getParticipants().stream()
                            .map(p -> new ParticipantDTO(p.getId(), p.getName(), p.getScore()))
                            .toList()
            );
        }

        return ResponseEntity.ok(dto);
    }
    @GetMapping("/by-code")
    public ResponseEntity<SessionResponseDTO> getSessionByAccessCode(
            @RequestParam String accessCode) {

        Session session = sessionService.getSessionByAccessCode(accessCode);

        SessionResponseDTO dto = new SessionResponseDTO();
        dto.setId(session.getId());
        dto.setActive(session.isActive());
        dto.setStartedAt(session.getStartedAt());
        dto.setAccessCode(session.getQuiz() != null && session.getQuiz().getAccessCode() != null
                ? session.getQuiz().getAccessCode().getCode() : null);

        if (session.getQuiz() != null) {
            dto.setQuizId(session.getQuiz().getId());
            dto.setQuizTitle(session.getQuiz().getTitle());
        }

        if (session.getInstructor() != null) {
            dto.setInstructorId(session.getInstructor().getId());
            dto.setInstructorName(session.getInstructor().getName());
        }

        if (session.getParticipants() != null) {
            dto.setParticipants(
                    session.getParticipants().stream()
                            .map(p -> new ParticipantDTO(p.getId(), p.getName(), p.getScore()))
                            .toList()
            );
        }

        return ResponseEntity.ok(dto);
    }

}