package com.logichain.filter;

import com.logichain.common.Journal;
import com.logichain.entity.Acteur;
import com.logichain.securite.Chemins;
import com.logichain.securite.Roles;
import com.logichain.securite.SessionActeur;
import com.logichain.service.ActeurService;
import com.logichain.service.PorteeService;
import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Protège toutes les pages qui ne sont pas publiques : exige une session ouverte contenant un acteur
 * encore actif. Expose aussi le contexte utilisateur aux JSP (ctxNom, ctxRoles, ctxRoleLibelle, ctxMenu, ctxCsrf).
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = "/*")
public class AuthFilter implements Filter {

    private static final Journal LOG = Journal.de(AuthFilter.class);

    @Inject
    private ActeurService acteurService;

    @Inject
    private PorteeService porteeService;

    private Predicate<Long> estActif;

    public AuthFilter() { }

    public AuthFilter(PorteeService porteeService, Predicate<Long> estActif) {
        this.porteeService = porteeService;
        this.estActif = estActif;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String chemin = Chemins.chemin(req);
        // Laisser passer les ressources statiques AVANT tout contrôle d'accès
        if (chemin.startsWith("/resources/") || chemin.startsWith("/css/") || chemin.startsWith("/js/")) {
            chain.doFilter(request, response);
            return;
        }
        HttpSession session = req.getSession(false);
        Acteur acteur = SessionActeur.lire(session);
        if (acteur != null) exposerContexte(req, session, acteur);

        if (porteeService.estPublic(chemin)) {
            // Un utilisateur déjà connecté qui ouvre la page de connexion est envoyé à l'accueil.
            if (acteur != null && "GET".equalsIgnoreCase(req.getMethod())
                    && (chemin.equals("/") || chemin.equals("/index.jsp"))
                    && req.getParameter("deconnecte") == null && req.getParameter("raison") == null) {
                res.sendRedirect(req.getContextPath() + "/accueil");
                return;
            }
            ReponsesSecurite.enTetesSecurite(res, false);
            chain.doFilter(request, response);
            return;
        }
        if (acteur == null) {
            LOG.info("Accès non authentifié refusé : " + chemin);
            ReponsesSecurite.versConnexion(req, res);
            return;
        }
        if (!compteActif(acteur.getId())) {
            Journal.audit("SESSION_REFUSEE", "id=" + acteur.getId(), "compte désactivé ou supprimé");
            try { session.invalidate(); } catch (IllegalStateException ignore) { /* déjà invalidée */ }
            ReponsesSecurite.versConnexion(req, res);
            return;
        }
        ReponsesSecurite.enTetesSecurite(res, true);
        chain.doFilter(request, response);
    }


    private boolean compteActif(Long id) {
        try {
            if (estActif == null) estActif = acteurService::estActif;
            return estActif.test(id);
        } catch (RuntimeException e) {
            LOG.erreur("Vérification du compte impossible (accès refusé par précaution)", e);
            return false;
        }
    }

    private void exposerContexte(HttpServletRequest req, HttpSession session, Acteur acteur) {
        Set<String> roles = SessionActeur.codesRoles(acteur);
        String principal = Roles.principal(roles);
        req.setAttribute("ctxNom", acteur.getNom());
        req.setAttribute("ctxRoles", roles);
        req.setAttribute("ctxRoleLibelle", principal == null ? "Utilisateur" : Roles.libelle(principal));
        req.setAttribute("ctxMenu", porteeService.menuPour(roles));
        req.setAttribute("ctxCsrf", SessionActeur.jetonCsrf(session));
    }
}
