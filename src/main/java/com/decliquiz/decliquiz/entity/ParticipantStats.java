package com.decliquiz.decliquiz.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "participant_stats")
public class ParticipantStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // Nom du participant

    private String avatar;
    private int points;  // Somme des scores
    private int numberQuiz; // Nombre de quiz joués
    private int position; // Classement général
}
