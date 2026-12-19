package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.model.StoryStatus;
import com.agile.projectmanager.model.TaskStatus;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * PATTERN FLYWEIGHT : une seule instance de chaque etat, partagee par toutes les
 * User Stories et toutes les Tasks (des milliers d'objets metier, 6 objets d'etat).
 * Les Tasks ont les memes statuts que les stories : on reutilise les memes etats.
 */
public final class FabriqueEtats {

    private static final Map<StoryStatus, EtatStory> CACHE = new EnumMap<>(StoryStatus.class);

    static {
        for (EtatStory e : List.of(new EtatAFaire(), new EtatEnCours(), new EtatBloque(),
                new EtatEnTest(), new EtatTeste(), new EtatTermine())) {
            CACHE.put(e.statut(), e);
        }
    }

    private FabriqueEtats() {
    }

    public static EtatStory pour(StoryStatus statut) {
        return CACHE.get(statut);
    }

    public static EtatStory pour(TaskStatus statut) {
        return CACHE.get(StoryStatus.valueOf(statut.name()));
    }

    public static int nombreInstances() {
        return CACHE.size();
    }
}
