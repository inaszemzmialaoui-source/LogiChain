package com.logichain.stub;

import com.logichain.port.ActeurCourant;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

/**
 * TEMPORAIRE : à supprimer quand ContexteUtilisateur (partie C) est disponible.
 * Identité choisie au démarrage du serveur :
 *   -Dlogichain.stub.acteurId=9101 -Dlogichain.stub.role=CLIENT
 * Sans propriété : gestionnaire 9001.
 */
@Alternative
@ApplicationScoped
public class StubActeurCourant implements ActeurCourant {

    @Override
    public long id() { return Long.getLong("logichain.stub.acteurId", 9001L); }

    @Override
    public String role() { return System.getProperty("logichain.stub.role", "GESTIONNAIRE"); }
}