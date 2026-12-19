package com.agile.projectmanager.pattern.strategy;

import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.pattern.decorator.RisqueDecorator;
import com.agile.projectmanager.pattern.decorator.ScoreStory;
import com.agile.projectmanager.pattern.decorator.ScoreValeur;
import com.agile.projectmanager.pattern.decorator.UrgenceDecorator;

import java.util.Comparator;

/**
 * Strategie concrete 3 - WSJF (SAFe) = Cout du delai / Taille du travail.
 * Le cout du delai est construit en EMPILANT des decorateurs (valeur + urgence + risque).
 */
public class WsjfStrategy implements PriorisationStrategy {

    private final ScoreStory coutDuDelai = new RisqueDecorator(new UrgenceDecorator(new ScoreValeur()));

    public double score(UserStory us) {
        return us.getStoryPoints() == 0 ? 0 : coutDuDelai.calculer(us) / us.getStoryPoints();
    }

    @Override
    public String nom() {
        return "WSJF";
    }

    @Override
    public Comparator<UserStory> comparateur() {
        return Comparator.<UserStory>comparingDouble(this::score).reversed()
                .thenComparing(UserStory::getPriorite);
    }
}
