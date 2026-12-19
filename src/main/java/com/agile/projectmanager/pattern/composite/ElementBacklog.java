package com.agile.projectmanager.pattern.composite;

import java.util.List;

/**
 * PATTERN COMPOSITE : Backlog > Epic > User Story forment un arbre.
 * Feuille et groupe offrent la meme interface : on calcule points et progression
 * sans se soucier du niveau.
 */
public interface ElementBacklog {
    String type();
    String titre();
    int storyPoints();
    int nombreStories();
    int pointsTermines();
    List<ElementBacklog> enfants();

    default int progressionPourcent() {
        return storyPoints() == 0 ? 0 : (int) Math.round(100.0 * pointsTermines() / storyPoints());
    }
}
