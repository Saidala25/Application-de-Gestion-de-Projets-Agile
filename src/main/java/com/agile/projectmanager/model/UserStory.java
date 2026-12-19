package com.agile.projectmanager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor
public class UserStory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String criteresAcceptation;

    /** Technique MoSCoW. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MoSCoW priorite = MoSCoW.SHOULD_HAVE;

    /** Valeur métier de 1 (faible) à 10 (forte). */
    @Min(1) @Max(10)
    private int valeurMetier = 5;

    /** Effort estimé en Story Points. */
    @Min(1)
    private int storyPoints = 1;

    /** Urgence de 1 a 10 (critere 4.2 : necessaire pour une prochaine livraison ?). */
    @Min(1) @Max(10)
    private int urgence = 5;

    /** Reduction de risque / dependances debloquees, de 1 a 10 (utilise par WSJF). */
    @Min(1) @Max(10)
    private int reductionRisque = 5;

    /** Position dans le backlog (1 = la plus prioritaire). */
    private int rang;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoryStatus statut = StoryStatus.TO_DO;

    /** Toute User Story appartient a une epic (l'epic par defaut si aucune n'est choisie). */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "epic_id")
    private Epic epic;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_backlog_id")
    private SprintBacklog sprintBacklog;

    @JsonIgnore
    @OneToMany(mappedBy = "userStory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();

    /** Score Valeur / Effort : plus il est élevé, plus la story est rentable. */
    @Transient
    public double getScoreValeurEffort() {
        return storyPoints == 0 ? 0 : (double) valeurMetier / storyPoints;
    }
}
