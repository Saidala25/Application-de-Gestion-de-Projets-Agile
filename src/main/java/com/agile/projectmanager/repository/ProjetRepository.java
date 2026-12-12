package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjetRepository extends JpaRepository<Projet, Long> {
}
