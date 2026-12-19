package com.agile.projectmanager.pattern.composite;

import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.model.UserStory;

import java.util.List;

/** Feuille du composite : une User Story. */
public class StoryFeuille implements ElementBacklog {
    private final UserStory story;

    public StoryFeuille(UserStory story) {
        this.story = story;
    }

    public String type() { return "USER_STORY"; }
    public String titre() { return story.getTitre(); }
    public int storyPoints() { return story.getStoryPoints(); }
    public int nombreStories() { return 1; }
    public int pointsTermines() { return story.getStatut() == StoryStatus.DONE ? story.getStoryPoints() : 0; }
    public List<ElementBacklog> enfants() { return List.of(); }
}
