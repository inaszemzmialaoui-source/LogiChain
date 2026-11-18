package com.logichain.service;

import com.logichain.enumeration.AccesRefuseException;
import com.logichain.enumeration.TransitionInterditeException;
import com.logichain.entity.EtatLot;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

/** Règles pures de la machine à états du lot (aucun accès base de données). */
@ApplicationScoped
public class TransitionService {

    // état actuel -> (état cible -> rôle autorisé)
    private static final Map<EtatLot, Map<EtatLot, String>> REGLES = Map.of(
        EtatLot.FABRIQUE,   Map.of(EtatLot.EN_TRANSIT, "TRANSPORTEUR"),
        EtatLot.EN_TRANSIT, Map.of(EtatLot.EN_STOCK,   "ENTREPOT"),
        EtatLot.EN_STOCK,   Map.of(EtatLot.LIVRE,      "ENTREPOT")
    );

    public void verifier(EtatLot actuel, EtatLot cible, String role) {
        String roleRequis = REGLES.getOrDefault(actuel, Map.of()).get(cible);
        if (roleRequis == null) {
            throw new TransitionInterditeException(actuel + " -> " + cible);
        }
        if (!roleRequis.equals(role)) {
            throw new AccesRefuseException(role + " ne peut pas faire " + actuel + " -> " + cible);
        }
    }
}
