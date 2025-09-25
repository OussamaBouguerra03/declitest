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

        // ✅ Adaptation AccessCode pour @OneToMany
        dto.setAccessCode(
                session.getQuiz() != null &&
                        session.getQuiz().getAccessCodes() != null &&
                        !session.getQuiz().getAccessCodes().isEmpty()
                        ? session.getQuiz().getAccessCodes().get(0).getCode()
                        : null
        );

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

                            .map(p -> new ParticipantDTO(
                                    p.getId(),
                                    p.getName(),
                                    p.getScore(),
                                    p.getSession() != null ? p.getSession().getId() : null,
                                    p.getAvatar()

                            ))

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

        // ✅ Adaptation AccessCode pour @OneToMany
        dto.setAccessCode(
                session.getQuiz() != null &&
                        session.getQuiz().getAccessCodes() != null &&
                        !session.getQuiz().getAccessCodes().isEmpty()
                        ? session.getQuiz().getAccessCodes().get(0).getCode()
                        : null
        );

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

                            .map(p -> new ParticipantDTO(
                                    p.getId(),
                                    p.getName(),
                                    p.getScore(),
                                    p.getSession() != null ? p.getSession().getId() : null,
                                    p.getAvatar()
                            ))
                            .map(p -> new ParticipantDTO(p.getId(), p.getName(), p.getScore(), p.getAvatar()))
                            .toList()
            );
        }

        return ResponseEntity.ok(dto);
    }

    @MessageMapping("/answer")
    @SendTo("/topic/scores")
    public String processAnswer(String message) {
        return "Received answer: " + message;
    }

    @MessageMapping("/slideChange")
    public void slideChange(SlideMessage message) {
        // Récupérer la session depuis l'AccessCode
        Session session = sessionService.getSessionByAccessCode(message.getCode());
        if (session != null) {
            session.setCurrentSlide(message.getCurrentSlide());
            sessionService.saveSession(session);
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
