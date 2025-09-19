package com.decliquiz.decliquiz.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String password;
    @Enumerated(EnumType.STRING) // Stocke le nom de l'enum au lieu de l'ordinal
    @Column(nullable = false)
    private Role role;
    @OneToOne(mappedBy = "instructeur", cascade = CascadeType.ALL)
    private AccessCode accessCode;
}
