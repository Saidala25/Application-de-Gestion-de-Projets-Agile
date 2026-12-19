package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/** Etat concret DONE. */
public final class EtatTermine implements EtatStory {
    @Override
    public StoryStatus statut() {
        return StoryStatus.DONE;
    }

    @Override
    public Set<StoryStatus> transitionsPossibles() {
        return Set.of();
    }
}
