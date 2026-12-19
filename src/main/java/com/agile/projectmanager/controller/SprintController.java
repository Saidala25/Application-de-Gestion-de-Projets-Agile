package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.SprintDto;
import com.agile.projectmanager.dto.StoryDto;
import com.agile.projectmanager.dto.TaskDto;
import com.agile.projectmanager.mapper.SprintMapper;
import com.agile.projectmanager.mapper.TaskMapper;
import com.agile.projectmanager.mapper.UserStoryMapper;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.model.SprintBacklog;
import com.agile.projectmanager.pattern.bridge.FormatRapport;
import com.agile.projectmanager.pattern.bridge.Rapport;
import com.agile.projectmanager.pattern.bridge.RapportSprint;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.service.SprintService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sprints")
public class SprintController {
    private final SprintService service;
    private final SprintMapper mapper;
    private final UserStoryMapper storyMapper;
    private final TaskMapper taskMapper;
    private final PermissionService permissions;

    public SprintController(SprintService service, SprintMapper mapper, UserStoryMapper storyMapper,
                            TaskMapper taskMapper, PermissionService permissions) {
        this.service = service;
        this.mapper = mapper;
        this.storyMapper = storyMapper;
        this.taskMapper = taskMapper;
        this.permissions = permissions;
    }

    @GetMapping("/{id}")
    public SprintDto.Response lire(@PathVariable Long id) {
        permissions.exigerSurSprint(id);
        return mapper.toResponse(service.trouver(id));
    }

    @PutMapping("/{id}")
    public SprintDto.Response modifier(@PathVariable Long id, @Valid @RequestBody SprintDto.Request r) {
        permissions.exigerSurSprint(id, Role.SCRUM_MASTER);
        return mapper.toResponse(service.modifier(id, mapper.toEntity(r)));
    }

    @PutMapping("/{id}/statut")
    public SprintDto.Response statut(@PathVariable Long id, @Valid @RequestBody SprintDto.StatutRequest r) {
        permissions.exigerSurSprint(id, Role.SCRUM_MASTER);
        return mapper.toResponse(service.changerStatut(id, r.statut()));
    }

    // ----- Sprint Backlog : selection des stories -----
    @GetMapping("/{id}/user-stories")
    public List<StoryDto.Response> stories(@PathVariable Long id) {
        permissions.exigerSurSprint(id);
        return service.stories(id).stream().map(storyMapper::toResponse).toList();
    }

    @PostMapping("/{id}/user-stories/{storyId}")
    public SprintDto.Response ajouterStory(@PathVariable Long id, @PathVariable Long storyId) {
        permissions.exigerSurSprint(id, Role.SCRUM_MASTER);
        return mapper.toResponse(service.ajouterStory(id, storyId));
    }

    @DeleteMapping("/{id}/user-stories/{storyId}")
    public SprintDto.Response retirerStory(@PathVariable Long id, @PathVariable Long storyId) {
        permissions.exigerSurSprint(id, Role.SCRUM_MASTER);
        return mapper.toResponse(service.retirerStory(id, storyId));
    }

    /** Les Tasks du sprint = celles de ses User Stories. */
    @GetMapping("/{id}/tasks")
    public List<TaskDto.Response> tasks(@PathVariable Long id) {
        permissions.exigerSurSprint(id);
        return service.trouver(id).getTasks().stream().map(taskMapper::toResponse).toList();
    }

    // ----- suivi et reporting -----
    @GetMapping("/{id}/burndown")
    public SprintDto.Burndown burndown(@PathVariable Long id) {
        permissions.exigerSurSprint(id);
        return mapper.burndown(service.trouver(id));
    }

    @GetMapping("/{id}/rapport")
    public ResponseEntity<String> rapport(@PathVariable Long id, @RequestParam(defaultValue = "texte") String format) {
        permissions.exigerSurSprint(id);
        SprintBacklog sprint = service.trouver(id);
        Rapport rapport = new RapportSprint(sprint, FormatRapport.depuis(format));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(rapport.contentType()))
                .body(rapport.generer());
    }
}
