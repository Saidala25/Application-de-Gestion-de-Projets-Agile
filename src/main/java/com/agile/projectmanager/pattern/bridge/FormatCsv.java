package com.agile.projectmanager.pattern.bridge;

import java.util.List;
import java.util.stream.Collectors;

public class FormatCsv implements FormatRapport {
    @Override
    public String formater(String titre, List<String> colonnes, List<List<String>> lignes) {
        StringBuilder sb = new StringBuilder(ligne(colonnes)).append("\n");
        lignes.forEach(l -> sb.append(ligne(l)).append("\n"));
        return sb.toString();
    }

    private String ligne(List<String> valeurs) {
        return valeurs.stream()
                .map(v -> "\"" + (v == null ? "" : v.replace("\"", "\"\"")) + "\"")
                .collect(Collectors.joining(";"));
    }

    @Override
    public String contentType() {
        return "text/csv;charset=UTF-8";
    }
}
