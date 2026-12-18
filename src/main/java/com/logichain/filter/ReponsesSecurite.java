package com.logichain.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Réponses communes aux filtres de sécurité (redirection vers /login, refus 403, en-têtes). */
final class ReponsesSecurite {

    static final String PAGE_CONNEXION = "/login";

    private ReponsesSecurite() { }

    static void versConnexion(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + PAGE_CONNEXION);
    }

    static void interdit(HttpServletResponse res) throws IOException {
        res.sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    static void enTetesSecurite(HttpServletResponse res, boolean pageProtegee) {
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("Referrer-Policy", "same-origin");
        if (pageProtegee) {
            // Empêche d'afficher une page protégée depuis le cache du navigateur après déconnexion.
            res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            res.setHeader("Pragma", "no-cache");
        }
    }
}
