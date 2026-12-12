package com.agile.projectmanager.repository;

import com.agile.projectmanager.model.ProjetMembre;
import com.agile.projectmanager.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjetMembreRepository extends JpaRepository<ProjetMembre, Long> {

    List<ProjetMembre> findByProjetId(Long projetId);

    List<ProjetMembre> findByUserId(Long userId);

    List<ProjetMembre> findByProjetIdAndUserId(Long projetId, Long userId);

    boolean existsByProjetIdAndUserIdAndRole(Long projetId, Long userId, Role role);

    /** Sert a verifier qu'un utilisateur appartient bien au projet (ex. assignation d'une Task). */
    boolean existsByProjetIdAndUserId(Long projetId, Long userId);
}
