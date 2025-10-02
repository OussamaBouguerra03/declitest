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
                        int points = 0;

                        if (a.getQuestion() != null && a.getAnswer() != null &&
                                a.getAnswer().equals(a.getQuestion().getCorrectAnswer())) {

                            // Récupérer le participant
                            Participant participant = a.getParticipant();


                        }

                        return new AnswerDTO(
                                a.getParticipant() != null ? a.getParticipant().getName() : "Inconnu",
                                a.getQuestionIndex(),
                                a.getAnswer(),
                                points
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
            // Log des données reçues
            System.out.println("=== Réception d'une réponse ===");
            System.out.println("Code session: " + message.getCode());
            System.out.println("Participant: " + message.getPlayerName());
            System.out.println("Index question: " + message.getQuestionIndex());
            System.out.println("Réponse choisie: " + message.getAnswer());

            // Sauvegarder la réponse
            Answer savedAnswer = answerService.saveAnswer(message);

            // Log simplifié de la réponse sauvegardée
            System.out.println("Réponse sauvegardée en DB :");
            System.out.println("ID Answer: " + savedAnswer.getId());
            System.out.println("Participant: " + (savedAnswer.getParticipant() != null ? savedAnswer.getParticipant().getName() : "null"));
            System.out.println("Question: " + (savedAnswer.getQuestion() != null ? savedAnswer.getQuestion().getText() : "null"));
            System.out.println("Réponse: " + savedAnswer.getAnswer());

            // Calculer les points
            int points = 0;
            if (savedAnswer.getQuestion() != null &&
                    savedAnswer.getAnswer().equals(savedAnswer.getQuestion().getCorrectAnswer())) {

                int frozenTime = message.getTimeLeft(); // temps restant envoyé par le front

                if (frozenTime >= 25) points = 99;
                else if (frozenTime >= 20) points = 79;
                else if (frozenTime >= 15) points = 59;
                else if (frozenTime >= 10) points = 39;
                else if (frozenTime >= 5)  points = 19;
                else if (frozenTime >= 1)  points = 9;
                else points = 0;
            }


            // Mettre à jour le score du participant
            ParticipantDTO participantDTO = participantService.updateParticipantScore(
                    message.getCode(),
                    message.getPlayerName(),
                    points
            );

            // 🔹 ENVOI LIVE DE LA RÉPONSE AU FRONT INSTRUCTEUR
            Map<String, Object> payload = new HashMap<>();
            payload.put("playerName", message.getPlayerName());
            payload.put("answer", message.getAnswer());
            payload.put("questionIndex", message.getQuestionIndex());
            payload.put("points", points);

            // Topic spécifique pour les réponses en live
            messagingTemplate.convertAndSend(
                    "/topic/session/" + message.getCode() + "/answers",
                    payload
            );

            // Créer un DTO simplifié pour renvoyer au frontend
            AnswerDTO answerDTO = new AnswerDTO(
                    savedAnswer.getParticipant().getName(),
                    savedAnswer.getQuestionIndex(),
                    savedAnswer.getAnswer(),
                    points
            );

            return ResponseEntity.ok(answerDTO);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erreur lors de l'enregistrement de la réponse : " + e.getMessage());
        }
    }

}
