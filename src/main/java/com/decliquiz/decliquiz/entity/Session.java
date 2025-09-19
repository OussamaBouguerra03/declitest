package com.decliquiz.decliquiz.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accessCode;

    private boolean active = true;
    private int currentSlide=0;

    private LocalDateTime startedAt;

    @ManyToOne
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private User instructor;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<Participant> participants;



    @PrePersist
    protected void onStart() {
        startedAt = LocalDateTime.now();
    }
}
