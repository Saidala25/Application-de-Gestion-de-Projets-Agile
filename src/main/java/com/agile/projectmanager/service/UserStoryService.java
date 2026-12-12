package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.repository.UserStoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class UserStoryService {

    private final UserStoryRepository repository;
    private final ProductBacklogService backlogService;
    private final EpicService epicService;

    public UserStoryService(UserStoryRepository repository,
                            ProductBacklogService backlogService,
                            EpicService epicService) {
        this.repository = repository;
        this.backlogService = backlogService;
        this.epicService = epicService;
    }

    // ---------- CRUD ----------

    /** Ajoute une User Story en fin de Product Backlog. */
    public UserStory creer(Long backlogId, UserStory us, Long epicId) {
        ProductBacklog backlog = backlogService.trouver(backlogId);
        us.setId(null);
        us.setProductBacklog(backlog);
        us.setRang(repository.countByProductBacklogId(backlogId) + 1);
        us.setStatut(StoryStatus.TO_DO);
        if (epicId != null) {
            us.setEpic(epicService.trouver(epicId));
        }
        return repository.save(us);
    }

    @Transactional(readOnly = true)
    public UserStory trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserStory", id));
    }

    public UserStory modifier(Long id, UserStory donnees) {
        UserStory us = trouver(id);
        us.setTitre(donnees.getTitre());
        us.setDescription(donnees.getDescription());
        us.setCriteresAcceptation(donnees.getCriteresAcceptation());
        us.setPriorite(donnees.getPriorite());
        us.setValeurMetier(donnees.getValeurMetier());
        us.setStoryPoints(donnees.getStoryPoints());
        return repository.save(us);
    }

    public void supprimer(Long id) {
        UserStory us = trouver(id);
        Long backlogId = us.getProductBacklog().getId();
        repository.delete(us);
        repository.flush();
        renumeroter(backlogId);
    }

    // ---------- Consultation : filtrer / trier ----------

    /** Product Backlog trie par rang, avec filtres optionnels. */
    @Transactional(readOnly = true)
    public List<UserStory> lister(Long backlogId, StoryStatus statut, MoSCoW priorite) {
        if (statut != null) {
            return repository.findByProductBacklogIdAndStatutOrderByRangAsc(backlogId, statut);
        }
        if (priorite != null) {
            return repository.findByProductBacklogIdAndPrioriteOrderByRangAsc(backlogId, priorite);
        }
        return repository.findByProductBacklogIdOrderByRangAsc(backlogId);
    }

    // ---------- Priorisation ----------

    /** Deplace une story a une nouvelle position (priorisation manuelle). */
    public List<UserStory> deplacer(Long id, int nouveauRang) {
        UserStory us = trouver(id);
        Long backlogId = us.getProductBacklog().getId();
        List<UserStory> liste = new ArrayList<>(repository.findByProductBacklogIdOrderByRangAsc(backlogId));

        int cible = Math.max(1, Math.min(nouveauRang, liste.size())) - 1;
        liste.remove(us);
        liste.add(cible, us);
        return appliquerOrdre(liste);
    }

    /** Priorisation automatique : MoSCoW d'abord, puis score Valeur/Effort decroissant. */
    public List<UserStory> prioriserAutomatiquement(Long backlogId) {
        List<UserStory> liste = new ArrayList<>(repository.findByProductBacklogIdOrderByRangAsc(backlogId));
        liste.sort(Comparator
                .comparing(UserStory::getPriorite)
                .thenComparing(Comparator.comparingDouble(UserStory::getScoreValeurEffort).reversed()));
        return appliquerOrdre(liste);
    }

    // ---------- Liens et statut ----------

    public UserStory lierAEpic(Long id, Long epicId) {
        UserStory us = trouver(id);
        us.setEpic(epicId == null ? null : epicService.trouver(epicId));
        return repository.save(us);
    }

    public UserStory changerStatut(Long id, StoryStatus statut) {
        UserStory us = trouver(id);
        us.setStatut(statut);
        return repository.save(us);
    }

    // ---------- utilitaires ----------

    private List<UserStory> appliquerOrdre(List<UserStory> liste) {
        for (int i = 0; i < liste.size(); i++) {
            liste.get(i).setRang(i + 1);
        }
        return repository.saveAll(liste);
    }

    private void renumeroter(Long backlogId) {
        appliquerOrdre(new ArrayList<>(repository.findByProductBacklogIdOrderByRangAsc(backlogId)));
    }
}
