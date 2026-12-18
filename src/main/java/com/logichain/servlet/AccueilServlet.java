package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.securite.Roles;
import com.logichain.securite.SessionActeur;
import com.logichain.service.PorteeService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/** Page d'accueil après connexion : raccourcis adaptés aux rôles de l'acteur (/accueil). */
@WebServlet("/accueil")
public class AccueilServlet extends HttpServlet {

    @Inject
    private PorteeService porteeService;

    public AccueilServlet() { }

    public AccueilServlet(PorteeService porteeService) { this.porteeService = porteeService; }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Acteur acteur = SessionActeur.lire(req.getSession(false));
        if (acteur == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        Set<String> roles = SessionActeur.codesRoles(acteur);
        String principal = Roles.principal(roles);
        req.setAttribute("nomActeur", acteur.getNom());
        req.setAttribute("roleLibelle", principal == null ? "Utilisateur" : Roles.libelle(principal));
        req.setAttribute("menu", porteeService.menuPour(roles));
        resp.setHeader("Cache-Control", "no-store");
        req.getRequestDispatcher("/WEB-INF/partiec/accueil.jsp").forward(req, resp);
    }
}
