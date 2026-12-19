package com.agile.projectmanager.pattern.adapter;

import jakarta.validation.constraints.NotBlank;

/** "Adapte" : format d'un outil externe de type Jira (cle, resume, priorite texte, estimation). */
public record TicketExterne(
        @NotBlank String cle,
        @NotBlank String resume,
        String detail,
        String priorite,
        Integer estimation) {
}
