package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.TaskDto;
import com.agile.projectmanager.mapper.TaskMapper;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService service;
    private final TaskMapper mapper;
    private final PermissionService permissions;

    public TaskController(TaskService service, TaskMapper mapper, PermissionService permissions) {
        this.service = service;
        this.mapper = mapper;
        this.permissions = permissions;
    }

    @GetMapping("/{id}")
    public TaskDto.Response lire(@PathVariable Long id) {
        permissions.exigerSurTask(id);
        return mapper.toResponse(service.trouver(id));
    }

    @PutMapping("/{id}")
    public TaskDto.Response modifier(@PathVariable Long id, @Valid @RequestBody TaskDto.Request r) {
        permissions.exigerSurTask(id, Role.DEVELOPPEUR, Role.SCRUM_MASTER);
        return mapper.toResponse(service.modifier(id, mapper.toEntity(r)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        permissions.exigerSurTask(id, Role.DEVELOPPEUR, Role.SCRUM_MASTER);
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/statut")
    public TaskDto.Response statut(@PathVariable Long id, @Valid @RequestBody TaskDto.StatutRequest r) {
        permissions.exigerSurTask(id, Role.DEVELOPPEUR, Role.SCRUM_MASTER);
        return mapper.toResponse(service.changerStatut(id, r.statut()));
    }

    @PutMapping("/{id}/assignation")
    public TaskDto.Response affecter(@PathVariable Long id, @RequestBody TaskDto.AssignationRequest r) {
        permissions.exigerSurTask(id, Role.SCRUM_MASTER, Role.DEVELOPPEUR);
        return mapper.toResponse(service.affecter(id, r.userId()));
    }
}
