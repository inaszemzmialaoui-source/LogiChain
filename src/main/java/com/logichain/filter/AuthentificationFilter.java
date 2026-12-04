
package com.logichain.filter;

import com.logichain.entity.Acteur;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthentificationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        System.out.println(">>> AUTH FILTER EXECUTE : " + uri);
        String contextPath = req.getContextPath();
        String chemin = uri.substring(contextPath.length());

        // 1. Pages publiques
        if (chemin.equals("/login")
                || chemin.equals("/auth/login.jsp")
                || chemin.startsWith("/css/")
                || chemin.startsWith("/js/")
                || chemin.startsWith("/images/")) {

            chain.doFilter(request, response);
            return;
        }

        // 2. Vérifier la connexion
        HttpSession session = req.getSession(false);

        if (session == null) {
            res.sendRedirect(contextPath + "/login");
            return;
        }

        Acteur acteur =
                (Acteur) session.getAttribute("acteurConnecte");

        if (acteur == null) {
            res.sendRedirect(contextPath + "/login");
            return;
        }

        // 3. Déterminer le rôle nécessaire
        String roleRequis = null;

        if (chemin.equals("/transport/etape")) {
            roleRequis = "TRANSPORTEUR";
        }

        if (chemin.equals("/entrepot/reception")
                || chemin.equals("/entrepot/livraison")) {
            roleRequis = "ENTREPOT";
        }

        // 4. Vérifier le rôle
        if (roleRequis != null
                && !acteur.possedeRole(roleRequis)) {

            res.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Vous n'avez pas le droit d'effectuer cette action."
            );
            return;
        }

        // 5. Autoriser la requête
        chain.doFilter(request, response);
    }
}
