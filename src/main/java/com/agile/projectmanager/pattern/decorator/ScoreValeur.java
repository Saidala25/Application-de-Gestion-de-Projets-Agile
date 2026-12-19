package com.agile.projectmanager.pattern.decorator;

import com.agile.projectmanager.model.UserStory;

/** Composant de base : le score est la valeur metier. */
public class ScoreValeur implements ScoreStory {
    @Override
    public double calculer(UserStory us) {
        return us.getValeurMetier();
    }
}
