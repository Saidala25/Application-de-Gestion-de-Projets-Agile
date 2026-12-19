package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/** Etat concret IN_TEST. */
public final class EtatEnTest implements EtatStory {
    @Override
    public StoryStatus statut() {
        return StoryStatus.IN_TEST;
    }

    @Override
    public Set<StoryStatus> transitionsPossibles() {
        return Set.of(StoryStatus.IN_PROGRESS, StoryStatus.TESTED);
    }
}
