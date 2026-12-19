package com.agile.projectmanager.dto;

import com.agile.projectmanager.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class TaskDto {
    private TaskDto() {}

    public record Request(@NotBlank String titre, String description) {}

    public record Response(Long id, String titre, String description, TaskStatus statut,
                           Long userStoryId, Long assigneId, String assigneNom) {}

    public record StatutRequest(@NotNull TaskStatus statut) {}

    /** userId null = affectation automatique au developpeur le moins charge. */
    public record AssignationRequest(Long userId) {}
}
