package com.agile.projectmanager.pattern.decorator;

import com.agile.projectmanager.model.UserStory;

/** Decorateur concret : ajoute la reduction de risque au score deja calcule. */
public class RisqueDecorator extends ScoreDecorator {
    public RisqueDecorator(ScoreStory decore) {
        super(decore);
    }

    @Override
    public double calculer(UserStory us) {
        return super.calculer(us) + us.getReductionRisque();
    }
}
