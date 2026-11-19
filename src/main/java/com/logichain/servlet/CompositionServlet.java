package com.logichain.servlet;

import com.logichain.service.GenealogieService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.NoSuchElementException;

@WebServlet("/lots/composition")
public class CompositionServlet extends HttpServlet {

    @Inject
    private GenealogieService genealogieService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long lotId = lireLotId(req.getParameter("lotId"));
        if (lotId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant de lot invalide");
            return;
        }
        if ("1".equals(req.getParameter("succes"))) {
            req.setAttribute("message", "Composant ajouté.");
        }
        afficher(req, resp, lotId);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Long lotId = lireLotId(req.getParameter("lotId"));
        if (lotId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant de lot invalide");
            return;
        }
        String composantBrut = req.getParameter("lotComposantId");
        String quantiteBrute = req.getParameter("quantiteUtilisee");
        try {
            genealogieService.ajouterComposant(lotId, lireLong(composantBrut), lireQuantite(quantiteBrute));
            resp.sendRedirect(req.getContextPath() + "/lots/composition?lotId=" + lotId + "&succes=1");
        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("lotComposantIdSaisi", composantBrut);
            req.setAttribute("quantiteSaisie", quantiteBrute);
            afficher(req, resp, lotId);
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp, long lotId) throws ServletException, IOException {
        try {
            req.setAttribute("lot", genealogieService.infoLot(lotId));
            req.setAttribute("composants", genealogieService.composants(lotId));
            req.setAttribute("lotsDisponibles", genealogieService.lotsDisponiblesCommeComposant(lotId));
            req.getRequestDispatcher("/WEB-INF/lots/composition.jsp").forward(req, resp);
        } catch (NoSuchElementException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Lot introuvable");
        }
    }

    private static Long lireLotId(String brut) {
        try { return brut == null ? null : Long.valueOf(brut.trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private static Long lireLong(String brut) {
        if (brut == null || brut.isBlank()) return null;
        try { return Long.valueOf(brut.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Lot composant invalide."); }
    }

    private static BigDecimal lireQuantite(String brut) {
        if (brut == null || brut.isBlank()) return null;
        try { return new BigDecimal(brut.trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Quantité invalide."); }
    }
}