package com.logichain.securite;

import com.logichain.entity.Acteur;
import com.logichain.entity.Role;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Contrat de session LogiChain. Les noms d'attributs sont ceux que la partie A utilise déjà
 * (LotServlet, ProduitServlet, CreerLotServlet, header.jspf...) : les deux parties lisent la même session.
 */
public final class SessionActeur {

    public static final String ACTEUR = "acteurConnecte";   // entité Acteur
    public static final String ID = "acteurId";
    public static final String NOM = "acteurNom";
    public static final String ROLES = "roles";              // Set<Role>
    public static final String CSRF = "csrfToken";

    private static final SecureRandom ALEA = new SecureRandom();

    private SessionActeur() { }

    public static Acteur lire(HttpSession session) {
        if (session == null) return null;
        try {
            Object o = session.getAttribute(ACTEUR);
            return o instanceof Acteur a ? a : null;
        } catch (IllegalStateException e) {   // session déjà invalidée
            return null;
        }
    }

    public static void ecrire(HttpSession session, Acteur acteur) {
        session.setAttribute(ACTEUR, acteur);
        session.setAttribute(ID, acteur.getId());
        session.setAttribute(NOM, acteur.getNom());
        session.setAttribute(ROLES, acteur.getRoles());
        jetonCsrf(session);
    }

    public static Set<String> codesRoles(Acteur acteur) {
        Set<String> codes = new LinkedHashSet<>();
        if (acteur != null && acteur.getRoles() != null) {
            for (Role r : acteur.getRoles()) {
                if (r != null && r.getCode() != null) codes.add(Roles.normaliser(r.getCode()));
            }
        }
        return codes;
    }

    /** Jeton anti-CSRF de la session (créé à la première demande). */
    public static String jetonCsrf(HttpSession session) {
        Object existant = session.getAttribute(CSRF);
        if (existant instanceof String s && !s.isEmpty()) return s;
        byte[] octets = new byte[32];
        ALEA.nextBytes(octets);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        session.setAttribute(CSRF, jeton);
        return jeton;
    }

    public static boolean jetonValide(HttpSession session, String fourni) {
        if (session == null || fourni == null) return false;
        Object attendu = session.getAttribute(CSRF);
        if (!(attendu instanceof String s)) return false;
        return MessageDigest.isEqual(s.getBytes(StandardCharsets.UTF_8), fourni.getBytes(StandardCharsets.UTF_8));
    }
}
