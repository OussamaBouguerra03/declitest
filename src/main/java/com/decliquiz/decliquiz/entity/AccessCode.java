package com.decliquiz.decliquiz.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private LocalDateTime generatedAt;

    @ManyToOne
    @JoinColumn(name = "quiz_id")
    @JsonBackReference(value = "quiz-accessCode")
    private Quiz quiz;
    @ManyToOne
    @JoinColumn(name = "instructeur_id")
    private User instructeur;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}
