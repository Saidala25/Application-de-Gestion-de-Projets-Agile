package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.BacklogDto;
import com.agile.projectmanager.dto.StoryDto;
import com.agile.projectmanager.mapper.BacklogMapper;
import com.agile.projectmanager.mapper.UserStoryMapper;
import com.agile.projectmanager.model.*;
import com.agile.projectmanager.pattern.adapter.JiraTicketAdapter;
import com.agile.projectmanager.pattern.bridge.FormatRapport;
import com.agile.projectmanager.pattern.bridge.Rapport;
import com.agile.projectmanager.pattern.bridge.RapportBacklog;
import com.agile.projectmanager.pattern.command.ChangerOrdreCommande;
import com.agile.projectmanager.pattern.command.HistoriqueCommandes;
import com.agile.projectmanager.pattern.factory.PriorisationStrategyFactory;
import com.agile.projectmanager.pattern.strategy.PriorisationStrategy;
import com.agile.projectmanager.security.PermissionService;
import com.agile.projectmanager.service.*;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/backlogs")
public class BacklogController {
    private final ProductBacklogService service;
    private final EpicService epicService;
    private final StoryGestion stories; // = le proxy (PATTERN PROXY)
    private final ArbreBacklogService arbreService;
    private final BacklogMapper mapper;
    private final UserStoryMapper storyMapper;
    private final PriorisationStrategyFactory fabrique;
    private final JiraTicketAdapter jiraAdapter;
    private final HistoriqueCommandes historique;
    private final PermissionService permissions;

    public BacklogController(ProductBacklogService service, EpicService epicService, StoryGestion stories,
                             ArbreBacklogService arbreService, BacklogMapper mapper, UserStoryMapper storyMapper,
                             PriorisationStrategyFactory fabrique, JiraTicketAdapter jiraAdapter,
                             HistoriqueCommandes historique, PermissionService permissions) {
        this.service = service;
        this.epicService = epicService;
        this.stories = stories;
        this.arbreService = arbreService;
        this.mapper = mapper;
        this.storyMapper = storyMapper;
        this.fabrique = fabrique;
        this.jiraAdapter = jiraAdapter;
        this.historique = historique;
        this.permissions = permissions;
    }

    @GetMapping("/{id}")
    public BacklogDto.Response lire(@PathVariable Long id) {
        permissions.exigerSurBacklog(id);
        return mapper.toResponse(service.trouver(id));
    }

    @PutMapping("/{id}")
    public BacklogDto.Response modifier(@PathVariable Long id, @Valid @RequestBody BacklogDto.Request r) {
        permissions.exigerSurBacklog(id, Role.PRODUCT_OWNER);
        return mapper.toResponse(service.modifier(id, mapper.toEntity(r)));
    }

    // ----- epics -----
    @GetMapping("/{id}/epics")
    public List<BacklogDto.EpicResponse> epics(@PathVariable Long id) {
        permissions.exigerSurBacklog(id);
        return epicService.listerParBacklog(id).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{id}/epics")
    public ResponseEntity<BacklogDto.EpicResponse> creerEpic(@PathVariable Long id,
                                                            @Valid @RequestBody BacklogDto.EpicRequest r) {
        permissions.exigerSurBacklog(id, Role.PRODUCT_OWNER);
        Epic e = epicService.creer(id, mapper.toEntity(r));
        return ResponseEntity.created(URI.create("/api/epics/" + e.getId())).body(mapper.toResponse(e));
    }

    // ----- user stories -----
    @GetMapping("/{id}/user-stories")
    public List<StoryDto.Response> lister(@PathVariable Long id,
                                         @RequestParam(required = false) StoryStatus statut,
                                         @RequestParam(required = false) MoSCoW priorite) {
        return stories.lister(id, statut, priorite).stream().map(storyMapper::toResponse).toList();
    }

    @PostMapping("/{id}/user-stories")
    public ResponseEntity<StoryDto.Response> creerStory(@PathVariable Long id,
                                                       @Valid @RequestBody StoryDto.Request r) {
        UserStory us = stories.creer(id, storyMapper.toEntity(r), r.epicId());
        return ResponseEntity.created(URI.create("/api/user-stories/" + us.getId())).body(storyMapper.toResponse(us));
    }

    // ----- priorisation : FACTORY + STRATEGY + COMMAND -----
    @PostMapping("/{id}/priorisation")
    public List<StoryDto.Response> prioriser(@PathVariable Long id,
                                            @RequestParam(defaultValue = "MOSCOW") String technique) {
        PriorisationStrategy strategie = fabrique.creer(technique);
        historique.executer(id, new ChangerOrdreCommande(stories, id,
                () -> stories.prioriserAutomatiquement(id, strategie), "Priorisation " + strategie.nom()));
        return stories.lister(id, null, null).stream().map(storyMapper::toResponse).toList();
    }

    /** Annule la derniere action de priorisation / deplacement / statut du backlog (PATTERN COMMAND). */
    @PostMapping("/{id}/annuler")
    public BacklogDto.MessageResponse annuler(@PathVariable Long id) {
        return new BacklogDto.MessageResponse("Annule : " + historique.annulerDerniere(id));
    }

    // ----- COMPOSITE, ADAPTER, BRIDGE -----
    @GetMapping("/{id}/arbre")
    public BacklogDto.NoeudResponse arbre(@PathVariable Long id) {
        permissions.exigerSurBacklog(id);
        return mapper.toResponse(arbreService.construire(id));
    }

    @PostMapping("/{id}/import-jira")
    public ResponseEntity<List<StoryDto.Response>> importerJira(@PathVariable Long id,
                                                               @Valid @RequestBody BacklogDto.ImportJiraRequest r) {
        List<StoryDto.Response> crees = r.tickets().stream()
                .map(t -> stories.creer(id, jiraAdapter.convertir(t), null))
                .map(storyMapper::toResponse).toList();
        return ResponseEntity.status(201).body(crees);
    }

    @GetMapping("/{id}/rapport")
    public ResponseEntity<String> rapport(@PathVariable Long id, @RequestParam(defaultValue = "texte") String format) {
        Rapport rapport = new RapportBacklog(service.trouver(id).getNom(),
                stories.lister(id, null, null), FormatRapport.depuis(format));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(rapport.contentType()))
                .body(rapport.generer());
    }
}
