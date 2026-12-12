package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.ProductBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {
}
