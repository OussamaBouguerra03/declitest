package com.decliquiz.decliquiz.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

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
    @OneToMany(mappedBy = "instructeur", cascade = CascadeType.ALL)
    private List<AccessCode> accessCodes = new ArrayList<>();
}
