package com.agile.projectmanager.pattern.strategy;

import com.agile.projectmanager.model.UserStory;

import java.util.Comparator;

/**
 * PATTERN STRATEGY - interface commune a toutes les techniques de priorisation
 * (cahier des charges, point 4.2 : MoSCoW, Valeur vs Effort, WSJF).
 *
 * Chaque technique est une classe independante qui fournit sa facon de comparer
 * deux User Stories. Le contexte (UserStoryService) ne connait que cette interface :
 * ajouter une technique ne demande donc aucune modification du service.
 */
public interface PriorisationStrategy {

    /** Nom de la technique (sera utile pour la choisir depuis l'API). */
    String nom();

    /** Ordre de priorite : la story la plus prioritaire vient en premier. */
    Comparator<UserStory> comparateur();
}
