package com.decliquiz.decliquiz.controller;

import com.decliquiz.decliquiz.dto.AnswerDTO;
import com.decliquiz.decliquiz.dto.AnswerMessage;
import com.decliquiz.decliquiz.dto.ParticipantDTO;
import com.decliquiz.decliquiz.entity.Answer;
import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.Question;
import com.decliquiz.decliquiz.service.AnswerService;
import com.decliquiz.decliquiz.service.ParticipantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/answers")
@CrossOrigin(origins = "http://localhost:4200")

public class AnswerController {

    private final AnswerService answerService;
    private final ParticipantService participantService;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public AnswerController(AnswerService answerService,
                            ParticipantService participantService,
                            SimpMessagingTemplate messagingTemplate) {
        this.answerService = answerService;
        this.participantService = participantService;
        this.messagingTemplate = messagingTemplate;
    }
    @GetMapping("/byQuestion/{quizCode}/{questionIndex}")
    public ResponseEntity<List<AnswerDTO>> getAnswersByQuestion(
            @PathVariable String quizCode,
            @PathVariable Integer questionIndex) {
        try {
            List<Answer> answers = answerService.getAnswersByQuestion(quizCode, questionIndex);

            List<AnswerDTO> answerDTOs = answers.stream()
                    .map(a -> {
                        int questionPoints = (a.getPoints() != null) ? a.getPoints() : 0;
                        int totalScore = (a.getParticipant() != null) ? a.getParticipant().getScore() : 0;

                        return new AnswerDTO(
                                a.getParticipant() != null ? a.getParticipant().getName() : "Inconnu",
                                a.getQuestionIndex(),
                                a.getAnswer(),
                                questionPoints,
                                totalScore // ✅ envoyer le totalScore
                        );
                    })
                    .toList();

            return ResponseEntity.ok(answerDTOs);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping
    public ResponseEntity<?> submitAnswer(@RequestBody AnswerMessage message) {
        try {
            Answer savedAnswer = answerService.saveAnswer(message);

            Participant participant = savedAnswer.getParticipant();
            int questionPoints = savedAnswer.getPoints() != null ? savedAnswer.getPoints() : 0;

            // 🔹 Broadcast WebSocket → déjà bon, tu envoies totalScore ✅
            Map<String, Object> payload = new HashMap<>();
            payload.put("playerName", participant.getName());
            payload.put("answer", savedAnswer.getAnswer());
            payload.put("questionIndex", savedAnswer.getQuestionIndex());
            payload.put("questionPoints", questionPoints);
            payload.put("totalScore", participant.getScore());
            messagingTemplate.convertAndSend(
                    "/topic/session/" + message.getCode() + "/answers",
                    payload
            );

            // ✅ Réponse HTTP enrichie avec totalScore
            AnswerDTO answerDTO = new AnswerDTO(
                    participant.getName(),
                    savedAnswer.getQuestionIndex(),
                    savedAnswer.getAnswer(),
                    questionPoints,
                    participant.getScore() // ✅ totalScore
            );

            return ResponseEntity.ok(answerDTO);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Erreur lors de l'enregistrement de la réponse"));
        }
    }

}
