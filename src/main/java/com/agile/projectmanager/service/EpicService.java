package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.exception.ResourceNotFoundException;
import com.agile.projectmanager.model.Epic;
import com.agile.projectmanager.model.ProductBacklog;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.repository.EpicRepository;
import com.agile.projectmanager.repository.UserStoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EpicService {

    private final EpicRepository epicRepository;
    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogService backlogService;

    public EpicService(EpicRepository epicRepository,
                       UserStoryRepository userStoryRepository,
                       ProductBacklogService backlogService) {
        this.epicRepository = epicRepository;
        this.userStoryRepository = userStoryRepository;
        this.backlogService = backlogService;
    }

    public Epic creer(Long backlogId, Epic epic) {
        ProductBacklog backlog = backlogService.trouver(backlogId);
        epic.setId(null);
        epic.setParDefaut(false); // l'epic par defaut n'est creee que par le systeme
        epic.setProductBacklog(backlog);
        return epicRepository.save(epic);
    }

    @Transactional(readOnly = true)
    public List<Epic> listerParBacklog(Long backlogId) {
        return epicRepository.findByProductBacklogId(backlogId);
    }

    @Transactional(readOnly = true)
    public Epic trouver(Long id) {
        return epicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Epic", id));
    }

    /** L'epic qui accueille les User Stories sans epic dans ce backlog. */
    @Transactional(readOnly = true)
    public Epic epicParDefaut(Long backlogId) {
        return epicRepository.findByProductBacklogIdAndParDefautTrue(backlogId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic par defaut du backlog", backlogId));
    }

    public Epic modifier(Long id, Epic donnees) {
        Epic existant = trouver(id);
        existant.setTitre(donnees.getTitre());
        existant.setDescription(donnees.getDescription());
        return epicRepository.save(existant);
    }

    /**
     * Supprime l'epic ; ses User Stories passent dans l'epic par defaut du backlog.
     * L'epic par defaut elle-meme ne peut pas etre supprimee.
     */
    public void supprimer(Long id) {
        Epic epic = trouver(id);
        if (epic.isParDefaut()) {
            throw new BusinessRuleException("L'epic par defaut ne peut pas etre supprimee");
        }
        Epic parDefaut = epicParDefaut(epic.getProductBacklog().getId());
        userStoryRepository.findByEpicId(id).forEach(us -> us.setEpic(parDefaut));
        userStoryRepository.flush(); // la suppression en cascade ne doit plus voir ces stories
        epicRepository.delete(epic);
    }

    /** Visualisation des User Stories liees a un epic (point 4.3). */
    @Transactional(readOnly = true)
    public List<UserStory> userStoriesDeLEpic(Long epicId) {
        trouver(epicId);
        return userStoryRepository.findByEpicId(epicId);
    }
}
