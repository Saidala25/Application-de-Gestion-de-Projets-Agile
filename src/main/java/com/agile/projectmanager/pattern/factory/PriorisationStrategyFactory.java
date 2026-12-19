package com.agile.projectmanager.pattern.factory;

import com.agile.projectmanager.exception.BusinessRuleException;
import com.agile.projectmanager.pattern.strategy.*;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Supplier;

/**
 * PATTERN FACTORY (Factory Method simplifie) : cree la bonne strategie a partir de son nom.
 * Le controleur ne fait jamais "new MoscowStrategy()" : il demande a la fabrique.
 */
@Component
public class PriorisationStrategyFactory {

    private static final Map<String, Supplier<PriorisationStrategy>> CATALOGUE = Map.of(
            "MOSCOW", MoscowStrategy::new,
            "VALEUR_EFFORT", ValeurEffortStrategy::new,
            "WSJF", WsjfStrategy::new);

    public PriorisationStrategy creer(String nom) {
        String cle = nom == null ? "MOSCOW" : nom.trim().toUpperCase();
        Supplier<PriorisationStrategy> fournisseur = CATALOGUE.get(cle);
        if (fournisseur == null) {
            throw new BusinessRuleException("Technique inconnue : " + nom + " (choix : " + CATALOGUE.keySet() + ")");
        }
        return fournisseur.get();
    }
}
