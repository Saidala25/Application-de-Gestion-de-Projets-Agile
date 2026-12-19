package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.BacklogDto;
import com.agile.projectmanager.dto.StoryDto;
import com.agile.projectmanager.mapper.BacklogMapper;
import com.agile.projectmanager.mapper.UserStoryMapper;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.service.EpicService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/epics")
public class EpicController {
    private final EpicService service;
    private final BacklogMapper mapper;
    private final UserStoryMapper storyMapper;
    private final PermissionService permissions;

    public EpicController(EpicService service, BacklogMapper mapper, UserStoryMapper storyMapper,
                          PermissionService permissions) {
        this.service = service;
        this.mapper = mapper;
        this.storyMapper = storyMapper;
        this.permissions = permissions;
    }

    @GetMapping("/{id}")
    public BacklogDto.EpicResponse lire(@PathVariable Long id) {
        permissions.exigerSurEpic(id);
        return mapper.toResponse(service.trouver(id));
    }

    @PutMapping("/{id}")
    public BacklogDto.EpicResponse modifier(@PathVariable Long id, @Valid @RequestBody BacklogDto.EpicRequest r) {
        permissions.exigerSurEpic(id, Role.PRODUCT_OWNER);
        return mapper.toResponse(service.modifier(id, mapper.toEntity(r)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        permissions.exigerSurEpic(id, Role.PRODUCT_OWNER);
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    /** Visualisation des User Stories d'un epic (cahier 4.3). */
    @GetMapping("/{id}/user-stories")
    public List<StoryDto.Response> stories(@PathVariable Long id) {
        permissions.exigerSurEpic(id);
        return service.userStoriesDeLEpic(id).stream().map(storyMapper::toResponse).toList();
    }
}
