package com.agile.projectmanager.pattern.bridge;

import java.util.List;

public class FormatTexte implements FormatRapport {
    @Override
    public String formater(String titre, List<String> colonnes, List<List<String>> lignes) {
        StringBuilder sb = new StringBuilder(titre).append("\n").append("=".repeat(titre.length())).append("\n");
        sb.append(String.join(" | ", colonnes)).append("\n");
        lignes.forEach(l -> sb.append(String.join(" | ", l)).append("\n"));
        return sb.toString();
    }

    @Override
    public String contentType() {
        return "text/plain;charset=UTF-8";
    }
}
