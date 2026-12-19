package com.agile.projectmanager.pattern.builder;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.UserStory;

/**
 * PATTERN BUILDER : construit une UserStory pas a pas.
 * Les valeurs null sont ignorees : la story garde alors ses valeurs par defaut.
 */
public class UserStoryBuilder {

    private final UserStory us = new UserStory();

    public static UserStoryBuilder uneUserStory() {
        return new UserStoryBuilder();
    }

    public UserStoryBuilder titre(String titre) { us.setTitre(titre); return this; }
    public UserStoryBuilder description(String d) { us.setDescription(d); return this; }
    public UserStoryBuilder criteres(String c) { us.setCriteresAcceptation(c); return this; }
    public UserStoryBuilder priorite(MoSCoW p) { if (p != null) us.setPriorite(p); return this; }
    public UserStoryBuilder valeurMetier(Integer v) { if (v != null) us.setValeurMetier(v); return this; }
    public UserStoryBuilder urgence(Integer v) { if (v != null) us.setUrgence(v); return this; }
    public UserStoryBuilder reductionRisque(Integer v) { if (v != null) us.setReductionRisque(v); return this; }
    public UserStoryBuilder storyPoints(Integer v) { if (v != null) us.setStoryPoints(v); return this; }

    public UserStory build() {
        if (us.getTitre() == null || us.getTitre().isBlank()) {
            throw new BusinessRuleException("Le titre d'une User Story est obligatoire");
        }
        return us;
    }
}
