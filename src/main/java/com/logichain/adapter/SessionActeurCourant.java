package com.logichain.adapter;

import com.logichain.entity.Acteur;
import com.logichain.port.ActeurCourant;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Remplace StubActeurCourant : l'identité vient de la session ouverte par la partie C. */
@RequestScoped
public class SessionActeurCourant implements ActeurCourant {

    private static final String[] ROLES = {"FOURNISSEUR", "TRANSPORTEUR", "ENTREPOT", "CLIENT"};

    @Inject
    private HttpServletRequest request;

    private Acteur acteur() {
        HttpSession session = request.getSession(false);
        Acteur acteur = session == null ? null : (Acteur) session.getAttribute("acteurConnecte");
        if (acteur == null) {
            throw new SecurityException("Aucun utilisateur connecté.");
        }
        return acteur;
    }

    @Override
    public long id() {
        return acteur().getId();
    }

    /** ADMIN est traité comme le GESTIONNAIRE de la partie B (décision 5). */
    @Override
    public String role() {
        Acteur acteur = acteur();
        if (acteur.possedeRole("ADMIN")) {
            return "GESTIONNAIRE";
        }
        for (String role : ROLES) {
            if (acteur.possedeRole(role)) {
                return role;
            }
        }
        return "";
    }
}