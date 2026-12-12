package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.Epic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EpicRepository extends JpaRepository<Epic, Long> {
    List<Epic> findByProductBacklogId(Long productBacklogId);

    Optional<Epic> findByProductBacklogIdAndParDefautTrue(Long productBacklogId);
}
