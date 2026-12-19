package com.agile.projectmanager.dto;

import com.agile.projectmanager.pattern.adapter.TicketExterne;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public final class BacklogDto {
    private BacklogDto() {}

    public record Request(@NotBlank String nom, String description) {}

    public record Response(Long id, String nom, String description, Long projetId) {}

    public record EpicRequest(@NotBlank String titre, String description) {}

    public record EpicResponse(Long id, String titre, String description, boolean parDefaut,
                               Long backlogId, int nombreUserStories) {}

    /** Noeud de l'arbre Composite : Backlog > Epic > User Story. */
    public record NoeudResponse(String type, String titre, int storyPoints, int nombreStories,
                                int pointsTermines, int progressionPourcent, List<NoeudResponse> enfants) {}

    public record ImportJiraRequest(@NotEmpty List<@Valid TicketExterne> tickets) {}

    public record MessageResponse(String message) {}
}
