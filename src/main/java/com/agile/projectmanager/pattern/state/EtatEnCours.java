package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/** Etat concret IN_PROGRESS. */
public final class EtatEnCours implements EtatStory {
    @Override
    public StoryStatus statut() {
        return StoryStatus.IN_PROGRESS;
    }

    @Override
    public Set<StoryStatus> transitionsPossibles() {
        return Set.of(StoryStatus.TO_DO, StoryStatus.BLOCKED, StoryStatus.IN_TEST);
    }
}
