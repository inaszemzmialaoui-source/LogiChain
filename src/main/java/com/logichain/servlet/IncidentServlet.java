package com.logichain.servlet;

import com.logichain.entity.Incident;
import com.logichain.service.IncidentService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/rappel/declarer")
public class IncidentServlet extends HttpServlet {

    @Inject
    private IncidentService incidentService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        afficherFormulaire(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String lotIdBrut = req.getParameter("lotId");
        String description = req.getParameter("description");
        try {
            Incident incident = incidentService.declarer(lireLotId(lotIdBrut), description);
            // Redirection après POST : un rafraîchissement ne redéclare pas l'incident
            resp.sendRedirect(req.getContextPath() + "/rappel/resultat?incidentId=" + incident.getId());
        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("lotIdSaisi", lotIdBrut);
            req.setAttribute("descriptionSaisie", description);
            afficherFormulaire(req, resp);
        }
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("lots", incidentService.lotsPourSelection());
        req.getRequestDispatcher("/WEB-INF/rappel/declarer-incident.jsp").forward(req, resp);
    }

    private static Long lireLotId(String brut) {
        if (brut == null || brut.isBlank()) return null;
        try {
            return Long.valueOf(brut.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Lot invalide.");
        }
    }
}