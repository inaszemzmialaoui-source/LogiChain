package com.logichain.servlet;

import com.logichain.dto.LivraisonClientDto;
import com.logichain.service.LivraisonService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet({"/entrepot/livraison", "/client/mes-livraisons"})
public class LivraisonServlet extends HttpServlet {

    private static final String CHEMIN_CLIENT = "/client/mes-livraisons";

    @Inject
    private LivraisonService livraisonService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (CHEMIN_CLIENT.equals(req.getServletPath())) {
            afficherMesLivraisons(req, resp);
            return;
        }
        if ("1".equals(req.getParameter("succes"))) {
            req.setAttribute("message", "Livraison enregistrée.");
        }
        afficherFormulaire(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (CHEMIN_CLIENT.equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);   // la page du client est en lecture seule
            return;
        }
        req.setCharacterEncoding("UTF-8");
        String lotBrut = req.getParameter("lotId");
        String clientBrut = req.getParameter("clientId");
        String quantiteBrute = req.getParameter("quantite");
        String dateBrute = req.getParameter("dateLivraison");
        try {
            livraisonService.enregistrer(lireLong(lotBrut, "Lot invalide."), lireLong(clientBrut, "Client invalide."),
                    lireQuantite(quantiteBrute), lireDate(dateBrute));
            resp.sendRedirect(req.getContextPath() + "/entrepot/livraison?succes=1");
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("lotIdSaisi", lotBrut);
            req.setAttribute("clientIdSaisi", clientBrut);
            req.setAttribute("quantiteSaisie", quantiteBrute);
            req.setAttribute("dateSaisie", dateBrute);
            afficherFormulaire(req, resp);
        }
    }

    /** Aucun paramètre de la requête n'est lu ici : l'identité du client vient du service, donc du serveur. */
    private void afficherMesLivraisons(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<LivraisonClientDto> livraisons = livraisonService.mesLivraisons();
            req.setAttribute("livraisons", livraisons);
            req.setAttribute("rappelEnCours", livraisons.stream().anyMatch(LivraisonClientDto::isEnRappel));
            resp.setHeader("Cache-Control", "no-store");   // une page personnelle ne doit pas rester dans le cache du navigateur
            req.getRequestDispatcher("/WEB-INF/client/mes-livraisons.jsp").forward(req, resp);
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux clients");
        }
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("lotsEnStock", livraisonService.lotsEnStock());
        req.setAttribute("clients", livraisonService.clients());
        req.getRequestDispatcher("/WEB-INF/entrepot/livraison.jsp").forward(req, resp);
    }

    private static Long lireLong(String brut, String messageErreur) {
        if (brut == null || brut.isBlank()) return null;
        try { return Long.valueOf(brut.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(messageErreur); }
    }

    private static BigDecimal lireQuantite(String brut) {
        if (brut == null || brut.isBlank()) return null;
        try { return new BigDecimal(brut.trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Quantité invalide."); }
    }

    private static LocalDate lireDate(String brut) {
        if (brut == null || brut.isBlank()) return null;
        try { return LocalDate.parse(brut.trim()); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Date invalide."); }
    }
}