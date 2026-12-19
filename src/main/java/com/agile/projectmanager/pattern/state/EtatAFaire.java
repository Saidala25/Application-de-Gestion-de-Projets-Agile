package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/** Etat concret TO_DO. */
public final class EtatAFaire implements EtatStory {
    @Override
    public StoryStatus statut() {
        return StoryStatus.TO_DO;
    }

    @Override
    public Set<StoryStatus> transitionsPossibles() {
        return Set.of(StoryStatus.IN_PROGRESS);
    }
}
