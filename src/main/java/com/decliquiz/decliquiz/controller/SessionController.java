package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.ParticipantDTO;
import com.decliquiz.decliquiz.dto.SessionResponseDTO;
import com.decliquiz.decliquiz.entity.JoinMessage;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Session;
import com.decliquiz.decliquiz.entity.SlideMessage;
import com.decliquiz.decliquiz.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {
    private final SimpMessagingTemplate messagingTemplate;


    @Autowired
    private SessionService sessionService;

    public SessionController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping("/start")
    public ResponseEntity<SessionResponseDTO> startSession(
            @RequestParam String code,
            @RequestParam Long instructorId) {

        Session session = sessionService.startSession(code, instructorId);

        SessionResponseDTO dto = new SessionResponseDTO();
        dto.setId(session.getId());
        dto.setActive(session.isActive());
        dto.setStartedAt(session.getStartedAt());
        dto.setCurrentSlide(session.getCurrentSlide());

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
                            .map(p -> new ParticipantDTO(p.getId(), p.getName(), p.getScore(), p.getAvatar()))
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
        dto.setCurrentSlide(session.getCurrentSlide());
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
                            .map(p -> new ParticipantDTO(p.getId(), p.getName(), p.getScore(), p.getAvatar()))
                            .toList()
            );
        }

        return ResponseEntity.ok(dto);
    }
    @MessageMapping("/answer") // client send here
    @SendTo("/topic/scores")   // all clients wait
    public String processAnswer(String message) {

        return "Received answer: " + message;
    }

    @MessageMapping("/slideChange")
    public void slideChange(SlideMessage message) {
        // message.getCode() et message.getCurrentSlide()
        Session session = sessionService.getSessionByAccessCode(message.getCode()); // récupère la session depuis l'accessCode
        if (session != null) {
            session.setCurrentSlide(message.getCurrentSlide());
            sessionService.saveSession(session); // sauvegarde la session
        }

        messagingTemplate.convertAndSend("/topic/slide/" + message.getCode(), message);
    }
    @MessageMapping("/join") // étudiant envoie ici
    public void joinSession(JoinMessage message) {
        // message contient : accessCode, name, avatar
        Participant participant = sessionService.addParticipantToSession(
                message.getAccessCode(), message.getName(), message.getAvatar()
        );

        // Broadcast à tous les clients connectés à cette session
        messagingTemplate.convertAndSend(
                "/topic/session/" + message.getAccessCode() + "/participants",
                new ParticipantDTO(participant)       );
    }

}