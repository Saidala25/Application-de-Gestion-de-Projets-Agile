package com.agile.projectmanager.service;

import com.agile.projectmanager.exception.ConflictException;
import com.agile.projectmanager.model.User;
import com.agile.projectmanager.repository.UserRepository;
import com.agile.projectmanager.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository repository, PasswordEncoder encoder, JwtService jwt) {
        this.repository = repository;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Inscription : le mot de passe est stocke chiffre (BCrypt), jamais en clair. */
    public User inscrire(String nom, String email, String motDePasse) {
        if (repository.findByEmail(email).isPresent()) {
            throw new ConflictException("Cet email est deja utilise");
        }
        User u = new User();
        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse(encoder.encode(motDePasse));
        return repository.save(u);
    }

    @Transactional(readOnly = true)
    public User trouverParEmail(String email) {
        return repository.findByEmail(email).orElseThrow(() -> new BadCredentialsException("Utilisateur inconnu"));
    }

    /** Connexion : renvoie le token JWT si l'email et le mot de passe sont corrects. */
    @Transactional(readOnly = true)
    public String connecter(String email, String motDePasse) {
        User u = repository.findByEmail(email)
                .filter(x -> encoder.matches(motDePasse, x.getMotDePasse()))
                .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe incorrect"));
        return jwt.generer(u.getEmail());
    }
}
