package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.SprintBacklog;
import com.agile.projectmanager.model.SprintStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {
    List<SprintBacklog> findByProjetIdOrderByIdAsc(Long projetId);
    boolean existsByProjetIdAndStatut(Long projetId, SprintStatus statut);
    int countByProjetId(Long projetId);
}
