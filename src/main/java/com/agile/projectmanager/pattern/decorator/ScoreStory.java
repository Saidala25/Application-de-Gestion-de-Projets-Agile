package com.agile.projectmanager.pattern.decorator;

import com.agile.projectmanager.model.UserStory;

/** PATTERN DECORATOR - composant : calcule un score pour une User Story. */
public interface ScoreStory {
    double calculer(UserStory us);
}
