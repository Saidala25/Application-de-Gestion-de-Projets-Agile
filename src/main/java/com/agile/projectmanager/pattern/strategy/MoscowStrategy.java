package com.agile.projectmanager.pattern.strategy;

import com.agile.projectmanager.model.UserStory;

import java.util.Comparator;

/**
 * Strategie concrete 1 - MoSCoW : Must, Should, Could, Won't (dans l'ordre de l'enum),
 * puis, a priorite egale, le meilleur score Valeur/Effort en premier.
 */
public class MoscowStrategy implements PriorisationStrategy {

    @Override
    public String nom() {
        return "MOSCOW";
    }

    @Override
    public Comparator<UserStory> comparateur() {
        return Comparator
                .comparing(UserStory::getPriorite)
                .thenComparing(Comparator.comparingDouble(UserStory::getScoreValeurEffort).reversed());
    }
}
