
package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.entity.EtatLot;
import com.logichain.service.LotService;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/transport/etape")
public class EtapeTransportServlet extends HttpServlet {

    @Inject
    private LotService lotService;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer la session
            HttpSession session = request.getSession(false);

            if (session == null) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED
                );
                return;
            }

            // 2. Récupérer l'acteur connecté
            Acteur acteur =
                    (Acteur) session.getAttribute("acteurConnecte");

            if (acteur == null
                    || !acteur.possedeRole("TRANSPORTEUR")) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Accès réservé aux transporteurs."
                );
                return;
            }

            // 3. Récupérer l'identifiant du lot
            Long lotId = Long.valueOf(
                    request.getParameter("lotId")
            );

            // 4. Récupérer l'identifiant depuis la session
            Long acteurId = acteur.getId();

            // 5. Effectuer la transition
            lotService.transitionner(
                    lotId,
                    EtatLot.EN_TRANSIT,
                    acteurId,
                    "TRANSPORTEUR"
            );

            // 6. Rediriger vers la liste des lots
            response.sendRedirect(
                    request.getContextPath() + "/lots"
            );

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (Exception e) {
            throw new ServletException(
                    "Erreur lors de la transition du lot.",
                    e
            );
        }
    }
}
