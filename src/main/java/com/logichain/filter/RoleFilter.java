package com.logichain.filter;

import com.logichain.common.Journal;
import com.logichain.entity.Acteur;
import com.logichain.securite.Chemins;
import com.logichain.securite.SessionActeur;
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

import java.io.IOException;
import java.util.Set;

/**
 * Contrôle les autorisations par rôle selon logichain-acces.properties.
 * Ne dépend pas de l'ordre d'exécution par rapport à AuthFilter : un utilisateur non connecté est redirigé
 * vers la connexion, un utilisateur connecté sans le bon rôle reçoit un 403.
 */
@WebFilter(filterName = "RoleFilter", urlPatterns = "/*")
public class RoleFilter implements Filter {

    @Inject
    private PorteeService porteeService;

    public RoleFilter() { }

    public RoleFilter(PorteeService porteeService) { this.porteeService = porteeService; }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String chemin = Chemins.chemin(req);
        if (porteeService.estPublic(chemin)) {
            chain.doFilter(request, response);
            return;
        }
        Acteur acteur = SessionActeur.lire(req.getSession(false));
        if (acteur == null) {
            ReponsesSecurite.versConnexion(req, res);
            return;
        }
        Set<String> roles = SessionActeur.codesRoles(acteur);
        if (!porteeService.peutAcceder(roles, chemin)) {
            Journal.audit("ACCES_REFUSE", "id=" + acteur.getId(), chemin + " roles=" + roles);
            ReponsesSecurite.interdit(res);
            return;
        }
        chain.doFilter(request, response);
    }
}
