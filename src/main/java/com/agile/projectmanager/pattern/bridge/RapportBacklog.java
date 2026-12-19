package com.agile.projectmanager.pattern.bridge;

import com.agile.projectmanager.model.UserStory;

import java.util.List;

public class RapportBacklog extends Rapport {
    private final String nom;
    private final List<UserStory> stories;

    public RapportBacklog(String nom, List<UserStory> stories, FormatRapport format) {
        super(format);
        this.nom = nom;
        this.stories = stories;
    }

    protected String titre() { return "Product Backlog : " + nom; }

    protected List<String> colonnes() {
        return List.of("Rang", "Titre", "Epic", "MoSCoW", "Valeur", "Points", "Statut");
    }

    protected List<List<String>> lignes() {
        return stories.stream().map(u -> List.of(String.valueOf(u.getRang()), u.getTitre(),
                u.getEpic().getTitre(), u.getPriorite().name(), String.valueOf(u.getValeurMetier()),
                String.valueOf(u.getStoryPoints()), u.getStatut().name())).toList();
    }
}
