package com.logichain.service;

import com.logichain.common.AccesInterditException;
import com.logichain.entity.Acteur;
import com.logichain.securite.Roles;
import com.logichain.securite.SessionActeur;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

/**
 * Contexte de l'utilisateur connecté pour la requête en cours. Lit la session sans jamais la créer.
 * Offre {@link #id()} et {@link #role()} : {@code ActeurCourantAdaptateur} s'en sert pour fournir l'acteur connecté
 * au port {@code ActeurCourant} utilisé par les services d'incidents et de livraisons.
 */
@RequestScoped
public class ContexteUtilisateur {

    @Inject
    private HttpServletRequest request;

    public ContexteUtilisateur() { }

    public ContexteUtilisateur(HttpServletRequest request) { this.request = request; }

    public Optional<Acteur> acteur() {
        HttpSession session = request.getSession(false);
        return Optional.ofNullable(SessionActeur.lire(session));
    }

    public boolean estConnecte() { return acteur().isPresent(); }

    /** Identifiant de l'acteur connecté, ou null. */
    public Long id() { return acteur().map(Acteur::getId).orElse(null); }

    public String nom() { return acteur().map(Acteur::getNom).orElse(null); }

    public Set<String> roles() {
        return acteur().map(SessionActeur::codesRoles).orElse(Collections.emptySet());
    }

    /** Rôle principal (ADMIN > GESTIONNAIRE > FOURNISSEUR > TRANSPORTEUR > ENTREPOT > CLIENT), ou null. */
    public String role() { return Roles.principal(roles()); }

    public boolean possedeRole(String code) { return roles().contains(Roles.normaliser(code)); }

    public boolean estAdmin() { return possedeRole(Roles.ADMIN); }

    /** @throws AccesInterditException si personne n'est connecté ou si aucun des rôles n'est possédé. */
    public void exigerRole(String... codes) {
        Set<String> mes = roles();
        for (String c : codes) {
            if (mes.contains(Roles.normaliser(c))) return;
        }
        throw new AccesInterditException("Accès réservé : " + String.join(", ", codes));
    }
}
