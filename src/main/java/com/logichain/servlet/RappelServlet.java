package com.logichain.servlet;

import com.logichain.dto.ResultatRappelDto;
import com.logichain.entity.Incident;
import com.logichain.service.IncidentService;
import com.logichain.service.RappelService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.NoSuchElementException;

@WebServlet({"/rappel/resultat", "/rappel/cloturer"})
public class RappelServlet extends HttpServlet {

    private static final String CHEMIN_CLOTURE = "/rappel/cloturer";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Inject
    private IncidentService incidentService;

    @Inject
    private RappelService rappelService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (CHEMIN_CLOTURE.equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);   // la clôture ne se fait que par POST
            return;
        }
        Long incidentId = lireIncidentId(req.getParameter("incidentId"));
        if (incidentId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant d'incident invalide");
            return;
        }
        if ("cloture".equals(req.getParameter("succes"))) {
            req.setAttribute("message", "Incident clôturé.");
        }
        afficher(req, resp, incidentId);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!CHEMIN_CLOTURE.equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        Long incidentId = lireIncidentId(req.getParameter("incidentId"));
        if (incidentId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant d'incident invalide");
            return;
        }
        try {
            incidentService.cloturer(incidentId);
            // Redirection après POST : un rafraîchissement ne renvoie pas la clôture
            resp.sendRedirect(req.getContextPath() + "/rappel/resultat?incidentId=" + incidentId + "&succes=cloture");
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Clôture réservée aux gestionnaires");
        } catch (NoSuchElementException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Incident introuvable");
        } catch (IllegalStateException e) {
            req.setAttribute("erreur", e.getMessage());   // incident déjà clos : on réaffiche la page avec le message
            afficher(req, resp, incidentId);
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp, long incidentId) throws ServletException, IOException {
        try {
            Incident incident = incidentService.trouver(incidentId);
            ResultatRappelDto resultat = rappelService.calculer(incident.getLotId());

            req.setAttribute("incident", incident);
            req.setAttribute("numeroLotOrigine", incidentService.numeroLot(incident.getLotId()));
            req.setAttribute("dateIncident", incident.getDateCreation().format(FORMAT_DATE));
            req.setAttribute("resultat", resultat);
            req.setAttribute("peutCloturer", incidentService.peutCloturer());
            req.getRequestDispatcher("/WEB-INF/rappel/resultat.jsp").forward(req, resp);
        } catch (NoSuchElementException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Incident introuvable");
        }
    }

    private static Long lireIncidentId(String brut) {
        try { return brut == null ? null : Long.valueOf(brut.trim()); }
        catch (NumberFormatException e) { return null; }
    }
}