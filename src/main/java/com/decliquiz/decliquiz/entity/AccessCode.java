package com.decliquiz.decliquiz.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code; // QUIZ-ABC123

    private LocalDateTime generatedAt;

    // chaque quiz a un seul code
    @OneToOne
    @JoinColumn(name = "quiz_id", unique = true)
    @JsonBackReference
    private Quiz quiz;

    // chaque instructeur peut avoir plusieurs codes
    @ManyToOne
    @JoinColumn(name = "instructeur_id") // retirer unique = true
    private User instructeur;
    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}
