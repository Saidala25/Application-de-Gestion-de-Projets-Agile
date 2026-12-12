package com.agile.projectmanager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Association User - Projet - Role.
 * Un utilisateur peut avoir plusieurs roles dans un meme projet
 * (une ligne par role) et des roles differents d'un projet a l'autre.
 */
@Entity
@Table(name = "projet_membre",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "projet_id", "role"}))
@Getter @Setter @NoArgsConstructor
public class ProjetMembre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id")
    private Projet projet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
}
