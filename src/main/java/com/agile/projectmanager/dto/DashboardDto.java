package com.agile.projectmanager.dto;

import com.agile.projectmanager.model.Role;
import com.agile.projectmanager.model.TaskStatus;

import java.util.List;
import java.util.Map;

public final class DashboardDto {
    private DashboardDto() {}

    public record ProjetResume(Long projetId, String nom, List<Role> roles) {}

    public record Response(Long userId, String nom, List<ProjetResume> projets,
                           Map<TaskStatus, Long> tachesParStatut) {}
}
