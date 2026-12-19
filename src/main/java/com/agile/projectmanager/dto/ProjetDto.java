package com.agile.projectmanager.dto;

import com.agile.projectmanager.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class ProjetDto {
    private ProjetDto() {}

    public record Request(@NotBlank String nom, String description, LocalDate dateDebut, LocalDate dateFin) {}

    public record Response(Long id, String nom, String description, LocalDate dateDebut, LocalDate dateFin,
                           Long backlogId) {}

    public record MembreRequest(@NotNull Long userId, @NotNull Role role) {}

    public record MembreResponse(Long id, Long userId, String userNom, Role role) {}
}
