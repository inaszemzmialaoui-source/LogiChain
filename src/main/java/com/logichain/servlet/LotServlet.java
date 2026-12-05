
package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.entity.EtatLot;
import com.logichain.entity.Lot;
import com.logichain.service.LotService;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/lots")
public class LotServlet extends HttpServlet {

    @Inject
    private LotService lotService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // =========================================
        // 1. VERIFICATION DE LA SESSION
        // =========================================

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        // =========================================
        // 2. RECUPERATION DE L'ACTEUR CONNECTE
        // =========================================

        Acteur acteur =
                (Acteur) session.getAttribute("acteurConnecte");

        if (acteur == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        // =========================================
        // 3. VERIFICATION DES ROLES
        // =========================================

        boolean estTransporteur =
                acteur.possedeRole("TRANSPORTEUR");

        boolean estEntrepot =
                acteur.possedeRole("ENTREPOT");

        boolean estAdmin =
                acteur.possedeRole("ADMIN");

        boolean estFournisseur =
                acteur.possedeRole("FOURNISSEUR");

        // =========================================
        // 4. TRANSMISSION DES ROLES A LA JSP
        // =========================================

        request.setAttribute("estTransporteur", estTransporteur);
        request.setAttribute("estEntrepot", estEntrepot);
        request.setAttribute("estAdmin", estAdmin);
        request.setAttribute("estFournisseur", estFournisseur);

        // =========================================
        // 5. DEBUG
        // =========================================

        System.out.println("========== DEBUG LOT SERVLET ==========");
        System.out.println("EMAIL : " + acteur.getEmail());
        System.out.println("NOM : " + acteur.getNom());

        System.out.println("ROLES : " +
                acteur.getRoles().stream()
                        .map(role -> role.getCode())
                        .toList());

        System.out.println("TRANSPORTEUR : " + estTransporteur);
        System.out.println("ENTREPOT : " + estEntrepot);
        System.out.println("ADMIN : " + estAdmin);
        System.out.println("FOURNISSEUR : " + estFournisseur);
        System.out.println("======================================");

        // =========================================
        // 6. RECHERCHE ET FILTRE
        // =========================================

        String numero = request.getParameter("numero");
        String etatParam = request.getParameter("etat");

        EtatLot etat = null;

        if (etatParam != null && !etatParam.trim().isEmpty()) {
            try {
                etat = EtatLot.valueOf(etatParam);
            } catch (IllegalArgumentException e) {
                etat = null;
            }
        }

        List<Lot> lots = lotService.trouverAvecFiltres(
                numero,
                etat
        );

        request.setAttribute("lots", lots);
        request.setAttribute("numeroRecherche", numero);
        request.setAttribute("etatRecherche", etatParam);

        // =========================================
        // 7. STATISTIQUES DU DASHBOARD
        // =========================================

        long totalLots = lotService.compterTous();

        long lotsFabriques =
                lotService.compterParEtat(EtatLot.FABRIQUE);

        long lotsEnTransit =
                lotService.compterParEtat(EtatLot.EN_TRANSIT);

        long lotsEnStock =
                lotService.compterParEtat(EtatLot.EN_STOCK);

        long lotsLivres =
                lotService.compterParEtat(EtatLot.LIVRE);

        // =========================================
        // 8. TRANSMISSION DES STATISTIQUES A LA JSP
        // =========================================

        request.setAttribute("totalLots", totalLots);
        request.setAttribute("lotsFabriques", lotsFabriques);
        request.setAttribute("lotsEnTransit", lotsEnTransit);
        request.setAttribute("lotsEnStock", lotsEnStock);
        request.setAttribute("lotsLivres", lotsLivres);

        // =========================================
        // 9. AFFICHAGE
        // =========================================

        request.getRequestDispatcher("/lots/liste.jsp")
                .forward(request, response);
    }
}
