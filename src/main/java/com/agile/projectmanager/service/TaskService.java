package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.pattern.state.FabriqueEtats;
import com.agile.projectmanager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class TaskService {
    private final TaskRepository repository;
    private final UserStoryRepository storyRepository;
    private final UserRepository userRepository;
    private final ProjetMembreRepository membreRepository;

    public TaskService(TaskRepository repository, UserStoryRepository storyRepository,
                       UserRepository userRepository, ProjetMembreRepository membreRepository) {
        this.repository = repository;
        this.storyRepository = storyRepository;
        this.userRepository = userRepository;
        this.membreRepository = membreRepository;
    }

    public Task creer(Long storyId, Task task) {
        UserStory us = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", storyId));
        task.setId(null);
        task.setUserStory(us);
        task.setStatut(TaskStatus.TO_DO);
        return repository.save(task);
    }

    @Transactional(readOnly = true)
    public Task trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    @Transactional(readOnly = true)
    public List<Task> listerParStory(Long storyId) {
        return repository.findByUserStoryId(storyId);
    }

    public Task modifier(Long id, Task donnees) {
        Task t = trouver(id);
        t.setTitre(donnees.getTitre());
        t.setDescription(donnees.getDescription());
        return repository.save(t);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    /** Statut controle par le PATTERN STATE (memes transitions que les User Stories). */
    public Task changerStatut(Long id, TaskStatus cible) {
        Task t = trouver(id);
        FabriqueEtats.pour(t.getStatut()).allerVers(StoryStatus.valueOf(cible.name()));
        t.setStatut(cible);
        return repository.save(t);
    }

    /**
     * Affecte la tache a un developpeur du projet.
     * userId null = affectation automatique au developpeur le moins charge (disponibilite).
     */
    public Task affecter(Long id, Long userId) {
        Task t = trouver(id);
        Long projetId = t.getUserStory().getEpic().getProductBacklog().getProjet().getId();
        Long choisi = userId != null ? userId : developpeurLeMoinsCharge(projetId);
        if (!membreRepository.existsByProjetIdAndUserIdAndRole(projetId, choisi, Role.DEVELOPPEUR)) {
            throw new BusinessRuleException("La tache ne peut etre affectee qu'a un developpeur de ce projet");
        }
        t.setAssigne(userRepository.findById(choisi)
                .orElseThrow(() -> new ResourceNotFoundException("User", choisi)));
        return repository.save(t);
    }

    private Long developpeurLeMoinsCharge(Long projetId) {
        return membreRepository.findByProjetId(projetId).stream()
                .filter(m -> m.getRole() == Role.DEVELOPPEUR)
                .map(m -> m.getUser().getId())
                .distinct()
                .min(Comparator.comparingLong(uid -> repository.countByAssigneIdAndStatutNot(uid, TaskStatus.DONE)))
                .orElseThrow(() -> new BusinessRuleException("Aucun developpeur dans ce projet"));
    }
}
