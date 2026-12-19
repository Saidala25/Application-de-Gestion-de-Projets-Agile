package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.AuthDto;
import com.agile.projectmanager.mapper.UserMapper;
import com.agile.projectmanager.repository.UserRepository;
import com.agile.projectmanager.security.UtilisateurCourant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository repository;
    private final UtilisateurCourant courant;
    private final UserMapper mapper;

    public UserController(UserRepository repository, UtilisateurCourant courant, UserMapper mapper) {
        this.repository = repository;
        this.courant = courant;
        this.mapper = mapper;
    }

    @GetMapping("/me")
    public AuthDto.UserResponse moi() {
        return mapper.toResponse(courant.get());
    }

    /** Liste des utilisateurs (pour retrouver un id avant de l'ajouter a un projet). */
    @GetMapping
    public List<AuthDto.UserResponse> lister() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }
}
