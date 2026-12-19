package com.agile.projectmanager.service;

import com.agile.projectmanager.model.Epic;
import com.agile.projectmanager.model.ProductBacklog;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.pattern.composite.ElementBacklog;
import com.agile.projectmanager.pattern.composite.GroupeBacklog;
import com.agile.projectmanager.pattern.composite.StoryFeuille;
import com.agile.projectmanager.repository.EpicRepository;
import com.agile.projectmanager.repository.UserStoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

/** Construit l'arbre Backlog > Epics > Stories (PATTERN COMPOSITE). */
@Service
@Transactional(readOnly = true)
public class ArbreBacklogService {
    private final ProductBacklogService backlogService;
    private final EpicRepository epicRepository;
    private final UserStoryRepository storyRepository;

    public ArbreBacklogService(ProductBacklogService backlogService, EpicRepository epicRepository,
                               UserStoryRepository storyRepository) {
        this.backlogService = backlogService;
        this.epicRepository = epicRepository;
        this.storyRepository = storyRepository;
    }

    public ElementBacklog construire(Long backlogId) {
        ProductBacklog backlog = backlogService.trouver(backlogId);
        GroupeBacklog racine = new GroupeBacklog("PRODUCT_BACKLOG", backlog.getNom());
        for (Epic epic : epicRepository.findByProductBacklogId(backlogId)) {
            GroupeBacklog noeud = new GroupeBacklog("EPIC", epic.getTitre());
            storyRepository.findByEpicId(epic.getId()).stream()
                    .sorted(Comparator.comparingInt(UserStory::getRang))
                    .forEach(us -> noeud.ajouter(new StoryFeuille(us)));
            racine.ajouter(noeud);
        }
        return racine;
    }
}
