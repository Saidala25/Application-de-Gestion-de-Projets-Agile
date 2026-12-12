package com.agile.projectmanager;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.repository.EpicRepository;
import com.agile.projectmanager.repository.UserRepository;
import com.agile.projectmanager.service.EpicService;
import com.agile.projectmanager.service.ProductBacklogService;
import com.agile.projectmanager.service.ProjetService;
import com.agile.projectmanager.service.UserStoryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProjetBacklogIntegrationTest {

    @Autowired ProjetService projetService;
    @Autowired ProductBacklogService backlogService;
    @Autowired EpicService epicService;
    @Autowired UserStoryService storyService;
    @Autowired UserRepository userRepository;
    @Autowired EpicRepository epicRepository;
    @PersistenceContext EntityManager em;

    private Projet nouveauProjet(String nom) {
        Projet p = new Projet();
        p.setNom(nom);
        return projetService.creer(p);
    }

    private UserStory story(String titre) {
        UserStory us = new UserStory();
        us.setTitre(titre);
        return us;
    }

    private User nouvelUtilisateur(String email) {
        User u = new User();
        u.setNom("Test");
        u.setEmail(email);
        u.setMotDePasse("x");
        return userRepository.save(u);
    }

    @Test
    void creerUnProjetCreeSonBacklogEtSonEpicParDefaut() {
        Projet projet = nouveauProjet("P1");
        ProductBacklog backlog = backlogService.trouverParProjet(projet.getId());

        List<Epic> epics = epicService.listerParBacklog(backlog.getId());
        assertEquals(1, epics.size());
        assertTrue(epics.get(0).isParDefaut());
        assertEquals(epics.get(0).getId(), epicService.epicParDefaut(backlog.getId()).getId());
    }

    @Test
    void storySansEpicVaDansLEpicParDefaut() {
        Long backlogId = backlogService.trouverParProjet(nouveauProjet("P1").getId()).getId();
        Epic parDefaut = epicService.epicParDefaut(backlogId);

        UserStory sans = storyService.creer(backlogId, story("sans epic"), null);
        assertEquals(parDefaut.getId(), sans.getEpic().getId());

        Epic e = new Epic();
        e.setTitre("Paiement");
        Epic epic = epicService.creer(backlogId, e);
        UserStory avec = storyService.creer(backlogId, story("avec epic"), epic.getId());
        assertEquals(epic.getId(), avec.getEpic().getId());

        // le backlog retrouve toutes ses stories a travers ses epics, rang 1 puis 2
        List<UserStory> toutes = storyService.lister(backlogId, null, null);
        assertEquals(2, toutes.size());
        assertEquals(1, toutes.get(0).getRang());
        assertEquals(2, toutes.get(1).getRang());
    }

    @Test
    void epicDUnAutreBacklogEstRefusee() {
        Long backlogA = backlogService.trouverParProjet(nouveauProjet("A").getId()).getId();
        Long backlogB = backlogService.trouverParProjet(nouveauProjet("B").getId()).getId();
        Epic e = new Epic();
        e.setTitre("Epic de B");
        Epic epicB = epicService.creer(backlogB, e);

        assertThrows(BusinessRuleException.class,
                () -> storyService.creer(backlogA, story("x"), epicB.getId()));
    }

    @Test
    void supprimerUneEpicReplaceSesStoriesDansLEpicParDefaut() {
        Long backlogId = backlogService.trouverParProjet(nouveauProjet("P1").getId()).getId();
        Epic parDefaut = epicService.epicParDefaut(backlogId);
        Epic e = new Epic();
        e.setTitre("A supprimer");
        Epic epic = epicService.creer(backlogId, e);
        UserStory us = storyService.creer(backlogId, story("s"), epic.getId());

        epicService.supprimer(epic.getId());
        em.flush();
        em.clear();

        assertFalse(epicRepository.existsById(epic.getId()));
        UserStory relue = storyService.trouver(us.getId());
        assertEquals(parDefaut.getId(), relue.getEpic().getId());
    }

    @Test
    void lEpicParDefautNePeutPasEtreSupprimee() {
        Long backlogId = backlogService.trouverParProjet(nouveauProjet("P1").getId()).getId();
        Long idDefaut = epicService.epicParDefaut(backlogId).getId();
        assertThrows(BusinessRuleException.class, () -> epicService.supprimer(idDefaut));
    }

    @Test
    void unUtilisateurPeutCumulerPlusieursRolesEtVarierSelonLeProjet() {
        Projet a = nouveauProjet("A");
        Projet b = nouveauProjet("B");
        User u = nouvelUtilisateur("multi@test.ma");

        projetService.ajouterRole(a.getId(), u.getId(), Role.PRODUCT_OWNER);
        projetService.ajouterRole(a.getId(), u.getId(), Role.DEVELOPPEUR);
        projetService.ajouterRole(b.getId(), u.getId(), Role.SCRUM_MASTER);

        assertEquals(List.of(Role.PRODUCT_OWNER, Role.DEVELOPPEUR), projetService.rolesDe(a.getId(), u.getId()));
        assertEquals(List.of(Role.SCRUM_MASTER), projetService.rolesDe(b.getId(), u.getId()));
        assertEquals(2, projetService.projetsDe(u.getId()).size());

        assertThrows(BusinessRuleException.class,
                () -> projetService.ajouterRole(a.getId(), u.getId(), Role.DEVELOPPEUR));
    }

    @Test
    void supprimerUnProjetSupprimeToutMemeAvecUnSprint() {
        Projet projet = nouveauProjet("P1");
        Long backlogId = backlogService.trouverParProjet(projet.getId()).getId();
        UserStory us = storyService.creer(backlogId, story("s"), null);
        User u = nouvelUtilisateur("membre@test.ma");
        projetService.ajouterRole(projet.getId(), u.getId(), Role.DEVELOPPEUR);

        SprintBacklog sprint = new SprintBacklog();
        sprint.setNom("Sprint 1");
        sprint.setProjet(projet);
        em.persist(sprint);
        us.setSprintBacklog(sprint);
        sprint.getUserStories().add(us);
        projet.getSprints().add(sprint);
        em.flush();

        projetService.supprimer(projet.getId());
        em.flush();
        em.clear();

        assertTrue(em.createQuery("select p from Projet p", Projet.class).getResultList().isEmpty());
        assertTrue(em.createQuery("select us from UserStory us", UserStory.class).getResultList().isEmpty());
        assertTrue(em.createQuery("select m from ProjetMembre m", ProjetMembre.class).getResultList().isEmpty());
        assertNotNull(userRepository.findByEmail("membre@test.ma").orElse(null)); // l'utilisateur, lui, reste
    }
}
