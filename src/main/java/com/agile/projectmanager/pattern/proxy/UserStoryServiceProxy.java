package com.agile.projectmanager.pattern.proxy;

import com.agile.projectmanager.model.*;
import com.agile.projectmanager.pattern.strategy.PriorisationStrategy;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.service.StoryGestion;
import com.agile.projectmanager.service.UserStoryService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PATTERN PROXY (proxy de protection) : meme interface que UserStoryService.
 * Il controle le role de l'utilisateur dans le projet, puis delegue au vrai service.
 * Les controleurs ne voient que StoryGestion : ils recoivent ce proxy (@Primary).
 * Regle : seul le Product Owner modifie le backlog ; tout membre peut lire et avancer le statut.
 */
@Service
@Primary
public class UserStoryServiceProxy implements StoryGestion {
    private final UserStoryService reel;
    private final PermissionService permissions;

    public UserStoryServiceProxy(UserStoryService reel, PermissionService permissions) {
        this.reel = reel;
        this.permissions = permissions;
    }

    public UserStory creer(Long backlogId, UserStory us, Long epicId) {
        permissions.exigerSurBacklog(backlogId, Role.PRODUCT_OWNER);
        return reel.creer(backlogId, us, epicId);
    }

    public UserStory trouver(Long id) {
        permissions.exigerSurStory(id);
        return reel.trouver(id);
    }

    public UserStory modifier(Long id, UserStory donnees) {
        permissions.exigerSurStory(id, Role.PRODUCT_OWNER);
        return reel.modifier(id, donnees);
    }

    public void supprimer(Long id) {
        permissions.exigerSurStory(id, Role.PRODUCT_OWNER);
        reel.supprimer(id);
    }

    public List<UserStory> lister(Long backlogId, StoryStatus statut, MoSCoW priorite) {
        permissions.exigerSurBacklog(backlogId);
        return reel.lister(backlogId, statut, priorite);
    }

    public List<UserStory> deplacer(Long id, int nouveauRang) {
        permissions.exigerSurStory(id, Role.PRODUCT_OWNER);
        return reel.deplacer(id, nouveauRang);
    }

    public List<UserStory> prioriserAutomatiquement(Long backlogId, PriorisationStrategy strategie) {
        permissions.exigerSurBacklog(backlogId, Role.PRODUCT_OWNER);
        return reel.prioriserAutomatiquement(backlogId, strategie);
    }

    public List<UserStory> restaurerOrdre(Long backlogId, List<Long> ordre) {
        permissions.exigerSurBacklog(backlogId, Role.PRODUCT_OWNER);
        return reel.restaurerOrdre(backlogId, ordre);
    }

    public UserStory lierAEpic(Long id, Long epicId) {
        permissions.exigerSurStory(id, Role.PRODUCT_OWNER);
        return reel.lierAEpic(id, epicId);
    }

    public UserStory changerStatut(Long id, StoryStatus statut) {
        permissions.exigerSurStory(id);
        return reel.changerStatut(id, statut);
    }

    public UserStory forcerStatut(Long id, StoryStatus statut) {
        permissions.exigerSurStory(id);
        return reel.forcerStatut(id, statut);
    }
}
