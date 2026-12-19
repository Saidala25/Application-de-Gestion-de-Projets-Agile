package com.agile.projectmanager.security;

import com.agile.projectmanager.model.User;
import com.agile.projectmanager.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Donne l'utilisateur connecte (retrouve a partir de l'email contenu dans le JWT). */
@Component
public class UtilisateurCourant {
    private final UserRepository repository;

    public UtilisateurCourant(UserRepository repository) {
        this.repository = repository;
    }

    public User get() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a.getName() == null) {
            throw new AccessDeniedException("Non authentifie");
        }
        return repository.findByEmail(a.getName())
                .orElseThrow(() -> new AccessDeniedException("Utilisateur inconnu"));
    }
}
