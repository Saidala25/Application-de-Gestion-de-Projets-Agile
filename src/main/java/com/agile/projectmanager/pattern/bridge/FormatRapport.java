package com.agile.projectmanager.pattern.bridge;

import com.agile.projectmanager.exception.BusinessRuleException;

import java.util.List;

/** PATTERN BRIDGE - cote "implementation" : COMMENT on ecrit le rapport (texte, CSV...). */
public interface FormatRapport {
    String formater(String titre, List<String> colonnes, List<List<String>> lignes);

    String contentType();

    static FormatRapport depuis(String nom) {
        String n = nom == null ? "texte" : nom.trim().toLowerCase();
        return switch (n) {
            case "csv" -> new FormatCsv();
            case "texte" -> new FormatTexte();
            default -> throw new BusinessRuleException("Format inconnu : " + nom + " (csv ou texte)");
        };
    }
}
