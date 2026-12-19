package com.agile.projectmanager.pattern.command;

import com.agile.projectmanager.service.StoryGestion;

import java.util.List;

/** Deplacement manuel ou priorisation automatique : on memorise l'ordre d'avant pour l'annulation. */
public class ChangerOrdreCommande implements Commande {
    private final StoryGestion gestion;
    private final Long backlogId;
    private final Runnable action;
    private final String description;
    private List<Long> ancienOrdre;

    public ChangerOrdreCommande(StoryGestion gestion, Long backlogId, Runnable action, String description) {
        this.gestion = gestion;
        this.backlogId = backlogId;
        this.action = action;
        this.description = description;
    }

    @Override
    public void executer() {
        ancienOrdre = gestion.lister(backlogId, null, null).stream().map(u -> u.getId()).toList();
        action.run();
    }

    @Override
    public void annuler() {
        gestion.restaurerOrdre(backlogId, ancienOrdre);
    }

    @Override
    public String description() {
        return description;
    }
}
