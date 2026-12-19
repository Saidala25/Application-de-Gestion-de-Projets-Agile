package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/** Etat concret TESTED. */
public final class EtatTeste implements EtatStory {
    @Override
    public StoryStatus statut() {
        return StoryStatus.TESTED;
    }

    @Override
    public Set<StoryStatus> transitionsPossibles() {
        return Set.of(StoryStatus.IN_PROGRESS, StoryStatus.DONE);
    }
}
