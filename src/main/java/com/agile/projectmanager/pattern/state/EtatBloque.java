package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/** Etat concret BLOCKED. */
public final class EtatBloque implements EtatStory {
    @Override
    public StoryStatus statut() {
        return StoryStatus.BLOCKED;
    }

    @Override
    public Set<StoryStatus> transitionsPossibles() {
        return Set.of(StoryStatus.IN_PROGRESS);
    }
}
