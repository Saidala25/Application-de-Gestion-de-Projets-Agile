package com.agile.projectmanager.pattern.composite;

import java.util.ArrayList;
import java.util.List;

/** Noeud du composite : un Epic (enfants = stories) ou le Backlog (enfants = epics). */
public class GroupeBacklog implements ElementBacklog {
    private final String type;
    private final String titre;
    private final List<ElementBacklog> enfants = new ArrayList<>();

    public GroupeBacklog(String type, String titre) {
        this.type = type;
        this.titre = titre;
    }

    public GroupeBacklog ajouter(ElementBacklog e) {
        enfants.add(e);
        return this;
    }

    public String type() { return type; }
    public String titre() { return titre; }
    public int storyPoints() { return enfants.stream().mapToInt(ElementBacklog::storyPoints).sum(); }
    public int nombreStories() { return enfants.stream().mapToInt(ElementBacklog::nombreStories).sum(); }
    public int pointsTermines() { return enfants.stream().mapToInt(ElementBacklog::pointsTermines).sum(); }
    public List<ElementBacklog> enfants() { return enfants; }
}
