package com.agile.projectmanager.controller;

import com.agile.projectmanager.dto.AuthDto;
import com.agile.projectmanager.mapper.UserMapper;
import com.agile.projectmanager.model.User;
import com.agile.projectmanager.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    private final UserMapper mapper;

    public AuthController(AuthService service, UserMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDto.UserResponse> inscrire(@Valid @RequestBody AuthDto.RegisterRequest r) {
        User u = service.inscrire(r.nom(), r.email(), r.motDePasse());
        return ResponseEntity.created(URI.create("/api/users/" + u.getId())).body(mapper.toResponse(u));
    }

    @PostMapping("/login")
    public AuthDto.TokenResponse connecter(@Valid @RequestBody AuthDto.LoginRequest r) {
        String token = service.connecter(r.email(), r.motDePasse());
        User u = service.trouverParEmail(r.email());
        return new AuthDto.TokenResponse(token, u.getId(), u.getNom(), u.getEmail());
    }
}
