package com.agile.projectmanager.pattern.strategy;

import com.agile.projectmanager.model.UserStory;

import java.util.Comparator;

/**
 * Strategie concrete 2 - Valeur vs Effort : le meilleur rapport valeur metier / story points
 * en premier, sans tenir compte de MoSCoW. A score egal, l'ordre MoSCoW departage.
 */
public class ValeurEffortStrategy implements PriorisationStrategy {

    @Override
    public String nom() {
        return "VALEUR_EFFORT";
    }

    @Override
    public Comparator<UserStory> comparateur() {
        return Comparator
                .comparingDouble(UserStory::getScoreValeurEffort).reversed()
                .thenComparing(UserStory::getPriorite);
    }
}
