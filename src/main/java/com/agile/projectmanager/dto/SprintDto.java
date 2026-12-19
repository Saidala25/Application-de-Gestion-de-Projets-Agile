package com.agile.projectmanager.dto;

import com.agile.projectmanager.model.SprintStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class SprintDto {
    private SprintDto() {}

    /** Le nom est optionnel a la creation (genere "Sprint N"). */
    public record Request(String nom, String objectif, LocalDate dateDebut, LocalDate dateFin) {}

    public record Response(Long id, String nom, String objectif, LocalDate dateDebut, LocalDate dateFin,
                           SprintStatus statut, Long projetId, int nombreUserStories, int pointsTotal) {}

    public record StatutRequest(@NotNull SprintStatus statut) {}

    public record Burndown(Long sprintId, int pointsTotal, int pointsTermines, int pointsRestants,
                           int progressionPourcent, int storiesTotal, int storiesTerminees) {}
}
