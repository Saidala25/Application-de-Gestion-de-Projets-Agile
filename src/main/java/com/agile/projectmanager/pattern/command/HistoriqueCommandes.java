package com.agile.projectmanager.pattern.command;

import com.agile.projectmanager.exception.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/** Invoker du pattern Command : pile d'annulation par backlog (en memoire). */
@Component
public class HistoriqueCommandes {
    private final Map<Long, Deque<Commande>> piles = new HashMap<>();

    public synchronized void executer(Long backlogId, Commande c) {
        c.executer();
        piles.computeIfAbsent(backlogId, k -> new ArrayDeque<>()).push(c);
    }

    /** Annule la derniere commande du backlog et renvoie sa description. */
    public synchronized String annulerDerniere(Long backlogId) {
        Deque<Commande> pile = piles.get(backlogId);
        if (pile == null || pile.isEmpty()) {
            throw new BusinessRuleException("Rien a annuler pour ce backlog");
        }
        Commande c = pile.pop();
        c.annuler();
        return c.description();
    }
}
