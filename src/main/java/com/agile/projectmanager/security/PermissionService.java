package com.agile.projectmanager.security;

import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.ProjetMembre;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Regles du chapitre 7 du cahier des charges : les droits dependent du ROLE DANS LE PROJET.
 * Sans role indique, il suffit d'etre membre du projet.
 */
@Service
@Transactional(readOnly = true)
public class PermissionService {
    private final UtilisateurCourant courant;
    private final ProjetMembreRepository membres;
    private final ProductBacklogRepository backlogs;
    private final EpicRepository epics;
    private final UserStoryRepository stories;
    private final SprintBacklogRepository sprints;
    private final TaskRepository tasks;

    public PermissionService(UtilisateurCourant courant, ProjetMembreRepository membres,
                             ProductBacklogRepository backlogs, EpicRepository epics,
                             UserStoryRepository stories, SprintBacklogRepository sprints,
                             TaskRepository tasks) {
        this.courant = courant;
        this.membres = membres;
        this.backlogs = backlogs;
        this.epics = epics;
        this.stories = stories;
        this.sprints = sprints;
        this.tasks = tasks;
    }

    public void exiger(Long projetId, Role... rolesAutorises) {
        Long userId = courant.get().getId();
        List<Role> miens = membres.findByProjetIdAndUserId(projetId, userId).stream()
                .map(ProjetMembre::getRole).toList();
        boolean ok = rolesAutorises.length == 0
                ? !miens.isEmpty()
                : Arrays.stream(rolesAutorises).anyMatch(miens::contains);
        if (!ok) {
            throw new AccessDeniedException(rolesAutorises.length == 0
                    ? "Vous ne faites pas partie de ce projet"
                    : "Role requis dans ce projet : " + Arrays.toString(rolesAutorises));
        }
    }

    public void exigerSurBacklog(Long backlogId, Role... roles) {
        exiger(backlogs.findById(backlogId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductBacklog", backlogId))
                .getProjet().getId(), roles);
    }

    public void exigerSurEpic(Long epicId, Role... roles) {
        exiger(epics.findById(epicId).orElseThrow(() -> new ResourceNotFoundException("Epic", epicId))
                .getProductBacklog().getProjet().getId(), roles);
    }

    public void exigerSurStory(Long storyId, Role... roles) {
        exiger(projetDe(stories.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", storyId))), roles);
    }

    public void exigerSurSprint(Long sprintId, Role... roles) {
        exiger(sprints.findById(sprintId).orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId))
                .getProjet().getId(), roles);
    }

    public void exigerSurTask(Long taskId, Role... roles) {
        exiger(projetDe(tasks.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task", taskId))
                .getUserStory()), roles);
    }

    private Long projetDe(UserStory us) {
        return us.getEpic().getProductBacklog().getProjet().getId();
    }
}
