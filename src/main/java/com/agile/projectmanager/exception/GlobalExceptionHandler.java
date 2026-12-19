package com.agile.projectmanager.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/** Transforme chaque exception en reponse JSON uniforme (format ProblemDetail, RFC 7807). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ProblemDetail erreur(HttpStatus statut, String message) {
        return ProblemDetail.forStatusAndDetail(statut, message);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail introuvable(ResourceNotFoundException e) {
        return erreur(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail regleMetier(BusinessRuleException e) {
        return erreur(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler({ConflictException.class, DataIntegrityViolationException.class})
    public ProblemDetail conflit(RuntimeException e) {
        return erreur(HttpStatus.CONFLICT, e instanceof ConflictException ? e.getMessage()
                : "Conflit avec une donnee existante");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail interdit(AccessDeniedException e) {
        return erreur(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail identifiants(BadCredentialsException e) {
        return erreur(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> erreurs.put(f.getField(), f.getDefaultMessage()));
        ProblemDetail pd = erreur(HttpStatus.BAD_REQUEST, "Donnees invalides");
        pd.setProperty("erreurs", erreurs);
        return pd;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail requeteIllisible(Exception e) {
        return erreur(HttpStatus.BAD_REQUEST, "Requete illisible ou valeur invalide (enum, date, nombre...)");
    }
}
