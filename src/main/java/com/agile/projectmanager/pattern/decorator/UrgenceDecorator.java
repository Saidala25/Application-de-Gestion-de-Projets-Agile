package com.agile.projectmanager.pattern.decorator;

import com.agile.projectmanager.model.UserStory;

/** Decorateur concret : ajoute la urgence au score deja calcule. */
public class UrgenceDecorator extends ScoreDecorator {
    public UrgenceDecorator(ScoreStory decore) {
        super(decore);
    }

    @Override
    public double calculer(UserStory us) {
        return super.calculer(us) + us.getUrgence();
    }
}
