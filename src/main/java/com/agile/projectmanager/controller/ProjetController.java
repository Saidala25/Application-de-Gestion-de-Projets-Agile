package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.BacklogDto;
import com.agile.projectmanager.dto.ProjetDto;
import com.agile.projectmanager.dto.SprintDto;
import com.agile.projectmanager.mapper.BacklogMapper;
import com.agile.projectmanager.mapper.ProjetMapper;
import com.agile.projectmanager.mapper.SprintMapper;
import com.agile.projectmanager.model.Projet;
import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.security.UtilisateurCourant;
import com.agile.projectmanager.service.ProductBacklogService;
import com.agile.projectmanager.service.ProjetService;
import com.agile.projectmanager.service.SprintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/projets")
public class ProjetController {
    private final ProjetService service;
    private final ProductBacklogService backlogService;
    private final SprintService sprintService;
    private final ProjetMapper mapper;
    private final BacklogMapper backlogMapper;
    private final SprintMapper sprintMapper;
    private final PermissionService permissions;
    private final UtilisateurCourant courant;

    public ProjetController(ProjetService service, ProductBacklogService backlogService,
                            SprintService sprintService, ProjetMapper mapper, BacklogMapper backlogMapper,
                            SprintMapper sprintMapper, PermissionService permissions, UtilisateurCourant courant) {
        this.service = service;
        this.backlogService = backlogService;
        this.sprintService = sprintService;
        this.mapper = mapper;
        this.backlogMapper = backlogMapper;
        this.sprintMapper = sprintMapper;
        this.permissions = permissions;
        this.courant = courant;
    }

    /** Le createur du projet en devient automatiquement Product Owner. */
    @PostMapping
    public ResponseEntity<ProjetDto.Response> creer(@Valid @RequestBody ProjetDto.Request r) {
        Projet p = service.creer(mapper.toEntity(r));
        service.ajouterRole(p.getId(), courant.get().getId(), Role.PRODUCT_OWNER);
        return ResponseEntity.created(URI.create("/api/projets/" + p.getId())).body(mapper.toResponse(p));
    }

    @GetMapping
    public List<ProjetDto.Response> mesProjets() {
        return service.projetsDe(courant.get().getId()).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProjetDto.Response lire(@PathVariable Long id) {
        permissions.exiger(id);
        return mapper.toResponse(service.trouver(id));
    }

    @PutMapping("/{id}")
    public ProjetDto.Response modifier(@PathVariable Long id, @Valid @RequestBody ProjetDto.Request r) {
        permissions.exiger(id, Role.PRODUCT_OWNER);
        return mapper.toResponse(service.modifier(id, mapper.toEntity(r)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        permissions.exiger(id, Role.PRODUCT_OWNER);
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ----- membres et roles -----
    @GetMapping("/{id}/membres")
    public List<ProjetDto.MembreResponse> membres(@PathVariable Long id) {
        permissions.exiger(id);
        return service.listerMembres(id).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{id}/membres")
    public ResponseEntity<ProjetDto.MembreResponse> ajouterRole(@PathVariable Long id,
                                                               @Valid @RequestBody ProjetDto.MembreRequest r) {
        permissions.exiger(id, Role.PRODUCT_OWNER);
        var m = service.ajouterRole(id, r.userId(), r.role());
        return ResponseEntity.created(URI.create("/api/projets/" + id + "/membres/" + m.getId()))
                .body(mapper.toResponse(m));
    }

    @DeleteMapping("/{id}/membres/{membreId}")
    public ResponseEntity<Void> retirerRole(@PathVariable Long id, @PathVariable Long membreId) {
        permissions.exiger(id, Role.PRODUCT_OWNER);
        service.retirerRole(id, membreId);
        return ResponseEntity.noContent().build();
    }

    // ----- backlog et sprints du projet -----
    @GetMapping("/{id}/backlog")
    public BacklogDto.Response backlog(@PathVariable Long id) {
        permissions.exiger(id);
        return backlogMapper.toResponse(backlogService.trouverParProjet(id));
    }

    @GetMapping("/{id}/sprints")
    public List<SprintDto.Response> sprints(@PathVariable Long id) {
        permissions.exiger(id);
        return sprintService.listerParProjet(id).stream().map(sprintMapper::toResponse).toList();
    }

    @PostMapping("/{id}/sprints")
    public ResponseEntity<SprintDto.Response> creerSprint(@PathVariable Long id,
                                                         @Valid @RequestBody SprintDto.Request r) {
        permissions.exiger(id, Role.SCRUM_MASTER);
        var s = sprintService.creer(id, sprintMapper.toEntity(r));
        return ResponseEntity.created(URI.create("/api/sprints/" + s.getId())).body(sprintMapper.toResponse(s));
    }
}
