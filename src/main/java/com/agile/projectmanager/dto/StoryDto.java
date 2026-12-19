package com.agile.projectmanager.dto;

import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.StoryStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class StoryDto {
    private StoryDto() {}

    /** Les champs numeriques sont optionnels (null = valeur par defaut). */
    public record Request(@NotBlank String titre, String description, String criteresAcceptation,
                          MoSCoW priorite,
                          @Min(1) @Max(10) Integer valeurMetier,
                          @Min(1) @Max(10) Integer urgence,
                          @Min(1) @Max(10) Integer reductionRisque,
                          @Min(1) Integer storyPoints,
                          Long epicId) {}

    public record Response(Long id, String titre, String description, String criteresAcceptation,
                           MoSCoW priorite, int valeurMetier, int urgence, int reductionRisque,
                           int storyPoints, int rang, StoryStatus statut, double scoreValeurEffort,
                           Long epicId, String epicTitre, Long sprintId) {}

    public record RangRequest(@Min(1) int rang) {}

    /** epicId null = retour dans l'epic par defaut. */
    public record EpicLienRequest(Long epicId) {}

    public record StatutRequest(@NotNull StoryStatus statut) {}
}
