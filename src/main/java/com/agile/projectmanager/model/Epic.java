package com.agile.projectmanager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor
public class Epic {

    public static final String NOM_EPIC_PAR_DEFAUT = "Sans epic";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    /** true pour l'epic qui accueille les User Stories sans epic choisie. */
    @Column(nullable = false)
    private boolean parDefaut = false;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_backlog_id")
    private ProductBacklog productBacklog;

    @JsonIgnore
    @OneToMany(mappedBy = "epic", cascade = CascadeType.ALL)
    private List<UserStory> userStories = new ArrayList<>();
}
