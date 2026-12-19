package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.StoryDto;
import com.agile.projectmanager.dto.TaskDto;
import com.agile.projectmanager.mapper.TaskMapper;
import com.agile.projectmanager.mapper.UserStoryMapper;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.model.UserStory;
import com.agile.projectmanager.pattern.command.ChangerOrdreCommande;
import com.agile.projectmanager.pattern.command.ChangerStatutCommande;
import com.agile.projectmanager.pattern.command.HistoriqueCommandes;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.service.StoryGestion;
import com.agile.projectmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/user-stories")
public class UserStoryController {
    private final StoryGestion stories; // = le proxy : il verifie les droits
    private final TaskService taskService;
    private final UserStoryMapper mapper;
    private final TaskMapper taskMapper;
    private final HistoriqueCommandes historique;
    private final PermissionService permissions;

    public UserStoryController(StoryGestion stories, TaskService taskService, UserStoryMapper mapper,
                               TaskMapper taskMapper, HistoriqueCommandes historique, PermissionService permissions) {
        this.stories = stories;
        this.taskService = taskService;
        this.mapper = mapper;
        this.taskMapper = taskMapper;
        this.historique = historique;
        this.permissions = permissions;
    }

    private Long backlogDe(Long storyId) {
        return stories.trouver(storyId).getEpic().getProductBacklog().getId();
    }

    @GetMapping("/{id}")
    public StoryDto.Response lire(@PathVariable Long id) {
        return mapper.toResponse(stories.trouver(id));
    }

    @PutMapping("/{id}")
    public StoryDto.Response modifier(@PathVariable Long id, @Valid @RequestBody StoryDto.Request r) {
        return mapper.toResponse(stories.modifier(id, mapper.toEntity(r)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        stories.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    /** Priorisation manuelle : deplace la story au rang demande (annulable). */
    @PutMapping("/{id}/rang")
    public List<StoryDto.Response> deplacer(@PathVariable Long id, @Valid @RequestBody StoryDto.RangRequest r) {
        Long backlogId = backlogDe(id);
        historique.executer(backlogId, new ChangerOrdreCommande(stories, backlogId,
                () -> stories.deplacer(id, r.rang()), "Deplacement de la story " + id + " au rang " + r.rang()));
        return stories.lister(backlogId, null, null).stream().map(mapper::toResponse).toList();
    }

    @PutMapping("/{id}/epic")
    public StoryDto.Response lierAEpic(@PathVariable Long id, @RequestBody StoryDto.EpicLienRequest r) {
        return mapper.toResponse(stories.lierAEpic(id, r.epicId()));
    }

    @PutMapping("/{id}/statut")
    public StoryDto.Response changerStatut(@PathVariable Long id, @Valid @RequestBody StoryDto.StatutRequest r) {
        historique.executer(backlogDe(id), new ChangerStatutCommande(stories, id, r.statut()));
        return mapper.toResponse(stories.trouver(id));
    }

    // ----- tasks de la story -----
    @GetMapping("/{id}/tasks")
    public List<TaskDto.Response> tasks(@PathVariable Long id) {
        permissions.exigerSurStory(id);
        return taskService.listerParStory(id).stream().map(taskMapper::toResponse).toList();
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<TaskDto.Response> creerTask(@PathVariable Long id, @Valid @RequestBody TaskDto.Request r) {
        permissions.exigerSurStory(id, Role.DEVELOPPEUR, Role.SCRUM_MASTER);
        var t = taskService.creer(id, taskMapper.toEntity(r));
        return ResponseEntity.created(URI.create("/api/tasks/" + t.getId())).body(taskMapper.toResponse(t));
    }
}
