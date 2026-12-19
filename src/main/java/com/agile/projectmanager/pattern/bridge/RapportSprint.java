package com.agile.projectmanager.pattern.bridge;

import com.agile.projectmanager.model.SprintBacklog;
import com.agile.projectmanager.model.TaskStatus;

import java.util.List;

public class RapportSprint extends Rapport {
    private final SprintBacklog sprint;

    public RapportSprint(SprintBacklog sprint, FormatRapport format) {
        super(format);
        this.sprint = sprint;
    }

    protected String titre() { return "Sprint : " + sprint.getNom() + " (" + sprint.getStatut() + ")"; }

    protected List<String> colonnes() {
        return List.of("Story", "Statut", "Points", "Taches terminees");
    }

    protected List<List<String>> lignes() {
        return sprint.getUserStories().stream().map(u -> {
            long faites = u.getTasks().stream().filter(t -> t.getStatut() == TaskStatus.DONE).count();
            return List.of(u.getTitre(), u.getStatut().name(), String.valueOf(u.getStoryPoints()),
                    faites + "/" + u.getTasks().size());
        }).toList();
    }
}
