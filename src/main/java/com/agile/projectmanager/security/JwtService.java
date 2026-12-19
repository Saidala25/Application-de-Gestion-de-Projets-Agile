package com.agile.projectmanager.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Cree et verifie les tokens JWT (signature HMAC-SHA). Le "subject" du token est l'email. */
@Service
public class JwtService {
    private final SecretKey cle;
    private final long dureeMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms:86400000}") long dureeMs) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeMs = dureeMs;
    }

    public String generer(String email) {
        long maintenant = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(maintenant))
                .expiration(new Date(maintenant + dureeMs))
                .signWith(cle)
                .compact();
    }

    /** Leve une JwtException si le token est invalide ou expire. */
    public String extraireEmail(String token) {
        return Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload().getSubject();
    }
}
