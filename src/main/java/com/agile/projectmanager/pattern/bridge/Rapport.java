package com.agile.projectmanager.pattern.bridge;

import java.util.List;

/**
 * PATTERN BRIDGE - cote "abstraction" : QUEL rapport (backlog, sprint...).
 * Elle detient un FormatRapport : on peut ajouter un type de rapport OU un format
 * sans toucher a l'autre hierarchie (2 x 2 combinaisons avec 4 classes, pas 6).
 */
public abstract class Rapport {
    private final FormatRapport format;

    protected Rapport(FormatRapport format) {
        this.format = format;
    }

    protected abstract String titre();
    protected abstract List<String> colonnes();
    protected abstract List<List<String>> lignes();

    public final String generer() {
        return format.formater(titre(), colonnes(), lignes());
    }

    public String contentType() {
        return format.contentType();
    }
}
