package com.agile.projectmanager.pattern.command;

import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.service.StoryGestion;

/** Changement de statut d'une story, annulable. */
public class ChangerStatutCommande implements Commande {
    private final StoryGestion gestion;
    private final Long storyId;
    private final StoryStatus nouveau;
    private StoryStatus ancien;

    public ChangerStatutCommande(StoryGestion gestion, Long storyId, StoryStatus nouveau) {
        this.gestion = gestion;
        this.storyId = storyId;
        this.nouveau = nouveau;
    }

    @Override
    public void executer() {
        ancien = gestion.trouver(storyId).getStatut();
        gestion.changerStatut(storyId, nouveau);
    }

    @Override
    public void annuler() {
        gestion.forcerStatut(storyId, ancien);
    }

    @Override
    public String description() {
        return "Statut de la story " + storyId + " : " + ancien + " -> " + nouveau;
    }
}
