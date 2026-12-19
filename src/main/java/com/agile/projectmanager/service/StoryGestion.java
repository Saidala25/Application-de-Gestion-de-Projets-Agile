package com.agile.projectmanager.service;

import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.pattern.strategy.PriorisationStrategy;

import java.util.List;

/**
 * PATTERN PROXY - interface commune au "vrai service" (UserStoryService)
 * et a son mandataire (UserStoryServiceProxy, qui verifie les droits avant de deleguer).
 */
public interface StoryGestion {
    UserStory creer(Long backlogId, UserStory us, Long epicId);
    UserStory trouver(Long id);
    UserStory modifier(Long id, UserStory donnees);
    void supprimer(Long id);
    List<UserStory> lister(Long backlogId, StoryStatus statut, MoSCoW priorite);
    List<UserStory> deplacer(Long id, int nouveauRang);
    List<UserStory> prioriserAutomatiquement(Long backlogId, PriorisationStrategy strategie);
    List<UserStory> restaurerOrdre(Long backlogId, List<Long> ordre);
    UserStory lierAEpic(Long id, Long epicId);
    UserStory changerStatut(Long id, StoryStatus statut);
    UserStory forcerStatut(Long id, StoryStatus statut);
}
