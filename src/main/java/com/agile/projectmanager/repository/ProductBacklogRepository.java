package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.ProductBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {
    Optional<ProductBacklog> findByProjetId(Long projetId);
}
