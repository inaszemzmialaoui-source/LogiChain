
package com.logichain.servlet;

import com.logichain.entity.EvenementTrace;
import com.logichain.entity.Lot;
import com.logichain.service.LotService;
import com.logichain.service.TracabiliteService;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/lots/historique")
public class HistoriqueServlet extends HttpServlet {

    @Inject
    private TracabiliteService tracabiliteService;
    @Inject
    private LotService lotService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String lotIdParam = request.getParameter("lotId");

        try {

            // CAS 1 : Historique détaillé d'un lot
            if (lotIdParam != null && !lotIdParam.isBlank()) {

                Long lotId = Long.valueOf(lotIdParam);

                List<EvenementTrace> historique =
                        tracabiliteService.trouverHistorique(lotId);

                request.setAttribute("historique", historique);
                request.setAttribute("lotId", lotId);
                request.setAttribute("lot", lotService.trouverParId(lotId));
                // ou le nom exact de la méthode findById dans LotService
                request.getRequestDispatcher(
                        "/lots/historique.jsp"
                ).forward(request, response);

            }

            // CAS 2 : Historique général de tous les lots
            else {

                List<Lot> lots =
                        tracabiliteService.trouverTousLesLots();

                request.setAttribute("lots", lots);

                request.getRequestDispatcher(
                        "/lots/historique-general.jsp"
                ).forward(request, response);

            }

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant du lot invalide."
            );
        }
    }
}
