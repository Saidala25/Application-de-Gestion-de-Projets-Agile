package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.DashboardDto;
import com.agile.projectmanager.model.TaskStatus;
import com.agile.projectmanager.model.User;
import com.agile.projectmanager.repository.TaskRepository;
import com.agile.projectmanager.security.UtilisateurCourant;
import com.agile.projectmanager.service.ProjetService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumMap;
import java.util.Map;

/** Tableau de bord personnel (cahier 8) : mes projets, mes roles, mes taches par statut. */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final UtilisateurCourant courant;
    private final ProjetService projetService;
    private final TaskRepository taskRepository;

    public DashboardController(UtilisateurCourant courant, ProjetService projetService, TaskRepository taskRepository) {
        this.courant = courant;
        this.projetService = projetService;
        this.taskRepository = taskRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public DashboardDto.Response monTableauDeBord() {
        User u = courant.get();
        var projets = projetService.projetsDe(u.getId()).stream()
                .map(p -> new DashboardDto.ProjetResume(p.getId(), p.getNom(), projetService.rolesDe(p.getId(), u.getId())))
                .toList();
        Map<TaskStatus, Long> parStatut = new EnumMap<>(TaskStatus.class);
        for (TaskStatus s : TaskStatus.values()) parStatut.put(s, 0L);
        taskRepository.findByAssigneId(u.getId()).forEach(t -> parStatut.merge(t.getStatut(), 1L, Long::sum));
        return new DashboardDto.Response(u.getId(), u.getNom(), projets, parStatut);
    }
}
