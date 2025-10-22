package com.decliquiz.decliquiz.dto;

import com.decliquiz.decliquiz.entity.Participant;
import com.decliquiz.decliquiz.entity.ParticipantStats;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionParticipantDTO {
    private Long id;             // optionnel : id du participant en session (temporaire)
    private String name;
    private String avatar;
    private int currentScore;    // score dans la session/quiz courant
    private int totalPoints;     // total historique depuis ParticipantStats
    private int numberQuiz;      // nb total de quiz joués (stats)
    private int position;        // classement général (stats)
    private boolean isNew;       // true si joueur nouveau (pas de stats)

    // Construire depuis un Participant (créé par sessionService)
    public SessionParticipantDTO(Participant p) {
        this.id = p.getId();
        this.name = p.getName();
        this.avatar = p.getAvatar();
        this.currentScore = p.getScore();
        this.totalPoints = 0;
        this.numberQuiz = 0;
        this.position = 0;
        this.isNew = true;
    }

    // Construire depuis Participant + ParticipantStats
    public SessionParticipantDTO(Participant p, ParticipantStats stats) {
        this.id = p.getId();
        this.name = p.getName();
        this.avatar = p.getAvatar();
        this.currentScore = p.getScore();
        this.totalPoints = stats != null ? stats.getPoints() : 0;
        this.numberQuiz = stats != null ? stats.getNumberQuiz() : 0;
        this.position = stats != null ? stats.getPosition() : 0;
        this.isNew = (stats == null);
    }
    // Optionnel: constructeur statique d'aide
    public static SessionParticipantDTO from(Participant p, ParticipantStats stats) {
        return new SessionParticipantDTO(p, stats);
    }
}
