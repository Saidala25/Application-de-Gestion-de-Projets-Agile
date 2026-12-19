package com.agile.projectmanager.pattern;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.pattern.adapter.JiraTicketAdapter;
import com.agile.projectmanager.pattern.adapter.TicketExterne;
import com.agile.projectmanager.pattern.bridge.FormatCsv;
import com.agile.projectmanager.pattern.builder.UserStoryBuilder;
import com.agile.projectmanager.pattern.composite.GroupeBacklog;
import com.agile.projectmanager.pattern.composite.StoryFeuille;
import com.agile.projectmanager.pattern.factory.PriorisationStrategyFactory;
import com.agile.projectmanager.pattern.state.FabriqueEtats;
import com.agile.projectmanager.pattern.strategy.PriorisationStrategy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests unitaires purs (sans Spring) des patterns du projet. */
class PatternsTest {

    private UserStory story(String titre, int valeur, int urgence, int risque, int points) {
        return UserStoryBuilder.uneUserStory().titre(titre).valeurMetier(valeur).urgence(urgence)
                .reductionRisque(risque).storyPoints(points).build();
    }

    @Test
    void stateEtFlyweight() {
        assertSame(FabriqueEtats.pour(StoryStatus.TO_DO), FabriqueEtats.pour(TaskStatus.TO_DO)); // meme objet partage
        assertEquals(6, FabriqueEtats.nombreInstances());
        assertEquals(StoryStatus.IN_PROGRESS, FabriqueEtats.pour(StoryStatus.TO_DO).allerVers(StoryStatus.IN_PROGRESS));
        assertThrows(BusinessRuleException.class, () -> FabriqueEtats.pour(StoryStatus.TO_DO).allerVers(StoryStatus.DONE));
        assertTrue(FabriqueEtats.pour(StoryStatus.DONE).transitionsPossibles().isEmpty());
    }

    @Test
    void wsjfPlaceLePetitTravailUrgentEnPremier() {
        UserStory petite = story("petite", 8, 8, 8, 2);   // (8+8+8)/2 = 12
        UserStory grosse = story("grosse", 8, 8, 8, 8);   // (8+8+8)/8 = 3
        List<UserStory> liste = new ArrayList<>(List.of(grosse, petite));
        PriorisationStrategy wsjf = new PriorisationStrategyFactory().creer("wsjf");
        liste.sort(wsjf.comparateur());
        assertEquals("petite", liste.get(0).getTitre());
    }

    @Test
    void factoryRefuseUneTechniqueInconnue() {
        PriorisationStrategyFactory f = new PriorisationStrategyFactory();
        assertEquals("MOSCOW", f.creer(null).nom());
        assertEquals("VALEUR_EFFORT", f.creer("valeur_effort").nom());
        assertThrows(BusinessRuleException.class, () -> f.creer("inconnue"));
    }

    @Test
    void compositeCalculeLesTotauxEtLaProgression() {
        UserStory fait = story("fait", 5, 5, 5, 2);
        fait.setStatut(StoryStatus.DONE);
        UserStory aFaire = story("a faire", 5, 5, 5, 2);
        GroupeBacklog epic = new GroupeBacklog("EPIC", "e").ajouter(new StoryFeuille(fait)).ajouter(new StoryFeuille(aFaire));
        GroupeBacklog backlog = new GroupeBacklog("PRODUCT_BACKLOG", "b").ajouter(epic);
        assertEquals(4, backlog.storyPoints());
        assertEquals(2, backlog.nombreStories());
        assertEquals(50, backlog.progressionPourcent());
    }

    @Test
    void adapterConvertitUnTicketJira() {
        JiraTicketAdapter adapter = new JiraTicketAdapter();
        UserStory us = adapter.convertir(new TicketExterne("ABC-1", "Payer", "detail", "Highest", 5));
        assertEquals("[ABC-1] Payer", us.getTitre());
        assertEquals(MoSCoW.MUST_HAVE, us.getPriorite());
        assertEquals(5, us.getStoryPoints());
        assertEquals(1, adapter.convertir(new TicketExterne("X-2", "Y", null, null, null)).getStoryPoints());
    }

    @Test
    void builderExigeUnTitre() {
        assertThrows(BusinessRuleException.class, () -> UserStoryBuilder.uneUserStory().titre(" ").build());
        assertEquals(5, UserStoryBuilder.uneUserStory().titre("t").valeurMetier(null).build().getValeurMetier());
    }

    @Test
    void bridgeFormatCsvEchappeLesGuillemets() {
        String csv = new FormatCsv().formater("t", List.of("A", "B"), List.of(List.of("x\"y", "z")));
        assertEquals("\"A\";\"B\"\n\"x\"\"y\";\"z\"\n", csv);
    }
}
