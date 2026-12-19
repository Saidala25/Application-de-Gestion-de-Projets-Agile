package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.repository.SprintBacklogRepository;
import com.agile.projectmanager.repository.UserStoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SprintService {
    private final SprintBacklogRepository repository;
    private final UserStoryRepository storyRepository;
    private final ProjetService projetService;

    public SprintService(SprintBacklogRepository repository, UserStoryRepository storyRepository,
                         ProjetService projetService) {
        this.repository = repository;
        this.storyRepository = storyRepository;
        this.projetService = projetService;
    }

    public SprintBacklog creer(Long projetId, SprintBacklog sprint) {
        Projet projet = projetService.trouver(projetId);
        sprint.setId(null);
        sprint.setProjet(projet);
        sprint.setStatut(SprintStatus.PLANIFIE);
        if (sprint.getNom() == null || sprint.getNom().isBlank()) {
            sprint.setNom("Sprint " + (repository.countByProjetId(projetId) + 1));
        }
        return repository.save(sprint);
    }

    @Transactional(readOnly = true)
    public SprintBacklog trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sprint", id));
    }

    @Transactional(readOnly = true)
    public List<SprintBacklog> listerParProjet(Long projetId) {
        return repository.findByProjetIdOrderByIdAsc(projetId);
    }

    public SprintBacklog modifier(Long id, SprintBacklog donnees) {
        SprintBacklog s = trouver(id);
        s.setNom(donnees.getNom());
        s.setObjectif(donnees.getObjectif());
        s.setDateDebut(donnees.getDateDebut());
        s.setDateFin(donnees.getDateFin());
        return repository.save(s);
    }

    /** PLANIFIE -> EN_COURS -> TERMINE. Un seul sprint EN_COURS par projet. */
    public SprintBacklog changerStatut(Long id, SprintStatus nouveau) {
        SprintBacklog s = trouver(id);
        boolean ok = (s.getStatut() == SprintStatus.PLANIFIE && nouveau == SprintStatus.EN_COURS)
                || (s.getStatut() == SprintStatus.EN_COURS && nouveau == SprintStatus.TERMINE);
        if (!ok) {
            throw new BusinessRuleException("Transition de sprint interdite : " + s.getStatut() + " -> " + nouveau);
        }
        if (nouveau == SprintStatus.EN_COURS
                && repository.existsByProjetIdAndStatut(s.getProjet().getId(), SprintStatus.EN_COURS)) {
            throw new BusinessRuleException("Un sprint est deja en cours dans ce projet");
        }
        if (nouveau == SprintStatus.TERMINE) {
            // les stories non terminees retournent dans le Product Backlog
            s.getUserStories().stream().filter(us -> us.getStatut() != StoryStatus.DONE)
                    .forEach(us -> us.setSprintBacklog(null));
            s.getUserStories().removeIf(us -> us.getSprintBacklog() == null);
        }
        s.setStatut(nouveau);
        return repository.save(s);
    }

    /** Selectionne une story du Product Backlog pour ce sprint (meme projet, pas deja dans un sprint). */
    public SprintBacklog ajouterStory(Long sprintId, Long storyId) {
        SprintBacklog s = trouver(sprintId);
        UserStory us = story(storyId);
        if (s.getStatut() == SprintStatus.TERMINE) {
            throw new BusinessRuleException("Ce sprint est termine");
        }
        if (!us.getEpic().getProductBacklog().getProjet().getId().equals(s.getProjet().getId())) {
            throw new BusinessRuleException("Cette story n'appartient pas au projet du sprint");
        }
        if (us.getSprintBacklog() != null) {
            throw new BusinessRuleException("Cette story est deja dans un sprint");
        }
        us.setSprintBacklog(s);
        s.getUserStories().add(us);
        return s;
    }

    public SprintBacklog retirerStory(Long sprintId, Long storyId) {
        SprintBacklog s = trouver(sprintId);
        UserStory us = story(storyId);
        if (us.getSprintBacklog() == null || !us.getSprintBacklog().getId().equals(sprintId)) {
            throw new BusinessRuleException("Cette story n'est pas dans ce sprint");
        }
        if (s.getStatut() == SprintStatus.TERMINE) {
            throw new BusinessRuleException("Ce sprint est termine");
        }
        us.setSprintBacklog(null);
        s.getUserStories().remove(us);
        return s;
    }

    @Transactional(readOnly = true)
    public List<UserStory> stories(Long sprintId) {
        trouver(sprintId);
        return storyRepository.findBySprintBacklogIdOrderByRangAsc(sprintId);
    }

    private UserStory story(Long id) {
        return storyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("UserStory", id));
    }
}
