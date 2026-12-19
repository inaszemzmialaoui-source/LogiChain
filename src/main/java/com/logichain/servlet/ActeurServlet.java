package com.logichain.servlet;

import com.logichain.common.AccesInterditException;
import com.logichain.common.Journal;
import com.logichain.common.RessourceIntrouvableException;
import com.logichain.common.ValidationException;
import com.logichain.dto.ActeurVue;
import com.logichain.dto.RoleVue;
import com.logichain.entity.Acteur;
import com.logichain.entity.Role;
import com.logichain.securite.Roles;
import com.logichain.securite.SessionActeur;
import com.logichain.service.ActeurService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Administration des acteurs et de leurs rôles (/admin/acteurs). Réservé au rôle ADMIN par RoleFilter,
 * revérifié par ActeurService. Toute modification est un POST protégé par jeton CSRF, suivi d'une redirection (PRG).
 */
@WebServlet("/admin/acteurs")
public class ActeurServlet extends HttpServlet {

    static final String FLASH_MESSAGE = "flashMessage";
    static final String FLASH_ERREUR = "flashErreur";

    @Inject
    private ActeurService acteurService;

    public ActeurServlet() { }

    public ActeurServlet(ActeurService acteurService) { this.acteurService = acteurService; }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Acteur> acteurs = acteurService.lister();
            Set<Long> inactifs = acteurService.idsInactifs();
            List<ActeurVue> vues = new ArrayList<>();
            for (Acteur a : acteurs) vues.add(vue(a, !inactifs.contains(a.getId())));

            List<RoleVue> roles = new ArrayList<>();
            for (Role r : acteurService.rolesDisponibles()) roles.add(new RoleVue(r.getCode(), Roles.libelle(r.getCode())));

            req.setAttribute("acteurs", vues);
            req.setAttribute("rolesDisponibles", roles);
            req.setAttribute("edition", trouverEdition(req, vues));
            transfererFlash(req);
            resp.setHeader("Cache-Control", "no-store");
            req.getRequestDispatcher("/admin/acteurs.jsp").forward(req, resp);
        } catch (AccesInterditException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (!SessionActeur.jetonValide(session, req.getParameter("_csrf"))) {
            Journal.audit("CSRF_REFUSE", "-", "/admin/acteurs");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Jeton de sécurité invalide");
            return;
        }
        String action = req.getParameter("action");
        try {
            session.setAttribute(FLASH_MESSAGE, executer(action, req));
        } catch (AccesInterditException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        } catch (ValidationException | RessourceIntrouvableException e) {
            session.setAttribute(FLASH_ERREUR, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/acteurs");
    }

    private String executer(String action, HttpServletRequest req) {
        if (action == null) throw new ValidationException("Action manquante.");
        switch (action) {
            case "creer":
                acteurService.creer(req.getParameter("nom"), req.getParameter("email"),
                        req.getParameter("motDePasse"), req.getParameter("organisation"), roles(req));
                return "Acteur créé.";
            case "modifier":
                acteurService.modifier(id(req), req.getParameter("nom"), req.getParameter("email"),
                        req.getParameter("organisation"));
                return "Acteur modifié.";
            case "roles":
                acteurService.definirRoles(id(req), roles(req));
                return "Rôles mis à jour.";
            case "motdepasse":
                acteurService.reinitialiserMotDePasse(id(req), req.getParameter("motDePasse"));
                return "Mot de passe réinitialisé.";
            case "activer":
                acteurService.definirActif(id(req), true);
                return "Compte activé.";
            case "desactiver":
                acteurService.definirActif(id(req), false);
                return "Compte désactivé.";
            case "supprimer":
                acteurService.supprimer(id(req));
                return "Acteur supprimé.";
            default:
                throw new ValidationException("Action inconnue.");
        }
    }

    private static Long id(HttpServletRequest req) {
        String brut = req.getParameter("id");
        try {
            return brut == null ? null : Long.valueOf(brut.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Identifiant invalide.");
        }
    }

    private static Set<String> roles(HttpServletRequest req) {
        Set<String> codes = new LinkedHashSet<>();
        String[] valeurs = req.getParameterValues("roles");
        if (valeurs != null) {
            for (String v : valeurs) if (v != null && !v.isBlank()) codes.add(v.trim());
        }
        return codes;
    }

    private static ActeurVue vue(Acteur a, boolean actif) {
        List<RoleVue> roles = new ArrayList<>();
        for (String code : SessionActeur.codesRoles(a)) roles.add(new RoleVue(code, Roles.libelle(code)));
        return new ActeurVue(a.getId(), a.getNom(), a.getEmail(), a.getOrganisation(), roles, actif);
    }

    private static ActeurVue trouverEdition(HttpServletRequest req, List<ActeurVue> vues) {
        String brut = req.getParameter("id");
        if (brut == null || brut.isBlank()) return null;
        try {
            Long id = Long.valueOf(brut.trim());
            return vues.stream().filter(v -> v.getId().equals(id)).findFirst().orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void transfererFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return;
        for (String cle : new String[]{FLASH_MESSAGE, FLASH_ERREUR}) {
            Object v = session.getAttribute(cle);
            if (v != null) {
                req.setAttribute(cle, v);
                session.removeAttribute(cle);
            }
        }
    }
}
