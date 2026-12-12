package com.agile.projectmanager.pattern.strategy;

import com.agile.projectmanager.model.MoSCoW;
import com.agile.projectmanager.model.UserStory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Test unitaire pur (sans Spring ni base de donnees) des deux strategies. */
class PriorisationStrategyTest {

    private UserStory story(String titre, MoSCoW priorite, int valeur, int points) {
        UserStory us = new UserStory();
        us.setTitre(titre);
        us.setPriorite(priorite);
        us.setValeurMetier(valeur);
        us.setStoryPoints(points);
        return us;
    }

    private List<String> titresTries(PriorisationStrategy strategie, UserStory... stories) {
        List<UserStory> liste = new ArrayList<>(List.of(stories));
        liste.sort(strategie.comparateur());
        return liste.stream().map(UserStory::getTitre).toList();
    }

    @Test
    void moscowClasseParPrioriteDAbordPuisParValeurEffort() {
        UserStory a = story("a", MoSCoW.COULD_HAVE, 10, 1); // score 10 mais COULD
        UserStory b = story("b", MoSCoW.MUST_HAVE, 2, 2);   // MUST, score 1
        UserStory c = story("c", MoSCoW.MUST_HAVE, 8, 2);   // MUST, score 4

        assertEquals(List.of("c", "b", "a"), titresTries(new MoscowStrategy(), a, b, c));
    }

    @Test
    void valeurEffortIgnoreMoscowEtClasseParScore() {
        UserStory a = story("a", MoSCoW.COULD_HAVE, 10, 1); // score 10
        UserStory b = story("b", MoSCoW.MUST_HAVE, 2, 2);   // score 1
        UserStory c = story("c", MoSCoW.MUST_HAVE, 8, 2);   // score 4

        assertEquals(List.of("a", "c", "b"), titresTries(new ValeurEffortStrategy(), a, b, c));
    }

    @Test
    void valeurEffortDepartageLesExAequoParMoscow() {
        UserStory a = story("a", MoSCoW.SHOULD_HAVE, 4, 2); // score 2
        UserStory b = story("b", MoSCoW.MUST_HAVE, 2, 1);   // score 2, plus prioritaire

        assertEquals(List.of("b", "a"), titresTries(new ValeurEffortStrategy(), a, b));
    }
}
