package com.agile.projectmanager.pattern.decorator;

import com.agile.projectmanager.model.UserStory;

/** Decorateur abstrait : possede un ScoreStory et lui ajoute un comportement. */
public abstract class ScoreDecorator implements ScoreStory {
    protected final ScoreStory decore;

    protected ScoreDecorator(ScoreStory decore) {
        this.decore = decore;
    }

    @Override
    public double calculer(UserStory us) {
        return decore.calculer(us);
    }
}
