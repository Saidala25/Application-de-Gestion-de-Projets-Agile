package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.pattern.strategy.MoscowStrategy;
import com.agile.projectmanager.pattern.strategy.PriorisationStrategy;
import com.agile.projectmanager.repository.UserStoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.agile.projectmanager.pattern.state.FabriqueEtats;

@Service
@Transactional
public class UserStoryService implements StoryGestion {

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

    /**
     * Ajoute une User Story en fin de Product Backlog.
     * Sans epicId, la story est rangee dans l'epic par defaut du backlog.
     */
    public UserStory creer(Long backlogId, UserStory us, Long epicId) {
        backlogService.trouver(backlogId); // verifie que le backlog existe
        us.setId(null);
        us.setEpic(resoudreEpic(backlogId, epicId));
        us.setRang(repository.countByEpicProductBacklogId(backlogId) + 1);
        us.setStatut(StoryStatus.TO_DO);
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
        us.setUrgence(donnees.getUrgence());
        us.setReductionRisque(donnees.getReductionRisque());
        return repository.save(us);
    }

    public void supprimer(Long id) {
        UserStory us = trouver(id);
        Long backlogId = backlogDe(us);
        repository.delete(us);
        repository.flush();
        renumeroter(backlogId);
    }

    // ---------- Consultation : filtrer / trier ----------

    /** Product Backlog trie par rang, avec filtres optionnels. */
    @Transactional(readOnly = true)
    public List<UserStory> lister(Long backlogId, StoryStatus statut, MoSCoW priorite) {
        if (statut != null) {
            return repository.findByEpicProductBacklogIdAndStatutOrderByRangAsc(backlogId, statut);
        }
        if (priorite != null) {
            return repository.findByEpicProductBacklogIdAndPrioriteOrderByRangAsc(backlogId, priorite);
        }
        return repository.findByEpicProductBacklogIdOrderByRangAsc(backlogId);
    }

    // ---------- Priorisation ----------

    /** Deplace une story a une nouvelle position (priorisation manuelle). */
    public List<UserStory> deplacer(Long id, int nouveauRang) {
        UserStory us = trouver(id);
        Long backlogId = backlogDe(us);
        List<UserStory> liste = new ArrayList<>(repository.findByEpicProductBacklogIdOrderByRangAsc(backlogId));

        int cible = Math.max(1, Math.min(nouveauRang, liste.size())) - 1;
        liste.remove(us);
        liste.add(cible, us);
        return appliquerOrdre(liste);
    }

    /**
     * Priorisation automatique selon la technique choisie (PATTERN STRATEGY).
     * Le service joue le role de "contexte" : il ne sait pas COMMENT on trie,
     * il delegue la comparaison a la strategie recue en parametre.
     */
    public List<UserStory> prioriserAutomatiquement(Long backlogId, PriorisationStrategy strategie) {
        List<UserStory> liste = new ArrayList<>(repository.findByEpicProductBacklogIdOrderByRangAsc(backlogId));
        liste.sort(strategie.comparateur());
        return appliquerOrdre(liste);
    }

    /** Par defaut : technique MoSCoW (comportement d'avant l'introduction du pattern). */
    public List<UserStory> prioriserAutomatiquement(Long backlogId) {
        return prioriserAutomatiquement(backlogId, new MoscowStrategy());
    }

    // ---------- Liens et statut ----------

    /** Change l'epic d'une story ; epicId null la replace dans l'epic par defaut. */
    public UserStory lierAEpic(Long id, Long epicId) {
        UserStory us = trouver(id);
        us.setEpic(resoudreEpic(backlogDe(us), epicId));
        return repository.save(us);
    }

    /** Changement de statut controle par le PATTERN STATE (transitions autorisees seulement). */
    public UserStory changerStatut(Long id, StoryStatus statut) {
        UserStory us = trouver(id);
        us.setStatut(FabriqueEtats.pour(us.getStatut()).allerVers(statut));
        return repository.save(us);
    }

    /** Utilise uniquement par l'annulation (PATTERN COMMAND) : retour a l'ancien statut. */
    public UserStory forcerStatut(Long id, StoryStatus statut) {
        UserStory us = trouver(id);
        us.setStatut(statut);
        return repository.save(us);
    }

    /** Remet les stories dans un ordre precedent (annulation d'un deplacement ou d'une priorisation). */
    public List<UserStory> restaurerOrdre(Long backlogId, List<Long> ordre) {
        Map<Long, UserStory> parId = repository.findByEpicProductBacklogIdOrderByRangAsc(backlogId).stream()
                .collect(Collectors.toMap(UserStory::getId, u -> u, (a, b) -> a, LinkedHashMap::new));
        List<UserStory> resultat = new ArrayList<>();
        for (Long id : ordre) {
            UserStory u = parId.remove(id);
            if (u != null) resultat.add(u);
        }
        resultat.addAll(parId.values()); // stories ajoutees depuis : en fin de liste
        return appliquerOrdre(resultat);
    }

    // ---------- utilitaires ----------

    private Long backlogDe(UserStory us) {
        return us.getEpic().getProductBacklog().getId();
    }

    /** epicId null -> epic par defaut ; sinon l'epic doit appartenir au meme backlog. */
    private Epic resoudreEpic(Long backlogId, Long epicId) {
        if (epicId == null) {
            return epicService.epicParDefaut(backlogId);
        }
        Epic epic = epicService.trouver(epicId);
        if (!epic.getProductBacklog().getId().equals(backlogId)) {
            throw new BusinessRuleException("Cette epic n'appartient pas au Product Backlog de la story");
        }
        return epic;
    }

    private List<UserStory> appliquerOrdre(List<UserStory> liste) {
        for (int i = 0; i < liste.size(); i++) {
            liste.get(i).setRang(i + 1);
        }
        return repository.saveAll(liste);
    }

    private void renumeroter(Long backlogId) {
        appliquerOrdre(new ArrayList<>(repository.findByEpicProductBacklogIdOrderByRangAsc(backlogId)));
    }
}
