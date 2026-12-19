package com.agile.projectmanager.pattern.state;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.model.StoryStatus;

import java.util.Set;

/**
 * PATTERN STATE : chaque statut est un objet qui sait vers quels statuts on peut aller.
 * Les objets d'etat n'ont aucune donnee propre : ils sont partages (voir FabriqueEtats = FLYWEIGHT).
 */
public interface EtatStory {
    StoryStatus statut();

    Set<StoryStatus> transitionsPossibles();

    default boolean peutAllerVers(StoryStatus cible) {
        return transitionsPossibles().contains(cible);
    }

    default StoryStatus allerVers(StoryStatus cible) {
        if (!peutAllerVers(cible)) {
            throw new BusinessRuleException("Transition interdite : " + statut() + " -> " + cible
                    + " (autorisees : " + transitionsPossibles() + ")");
        }
        return cible;
    }
}
