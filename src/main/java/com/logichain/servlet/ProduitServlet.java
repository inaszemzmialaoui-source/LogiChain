
package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.entity.Produit;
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

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    @Inject
    private LotService lotService;

    // =========================================
    // VERIFICATION ADMIN
    // =========================================

    private Acteur verifierAdmin(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return null;
        }

        Acteur acteur = (Acteur) session.getAttribute("acteurConnecte");

        if (acteur == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return null;
        }

        if (!acteur.possedeRole("ADMIN")) {
            response.sendRedirect(
                    request.getContextPath() + "/lots");
            return null;
        }

        return acteur;
    }

    // =========================================
    // GET : AFFICHAGE
    // =========================================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Acteur acteur = verifierAdmin(request, response);

        if (acteur == null) {
            return;
        }

        String action = request.getParameter("action");

        // Liste des produits
        if (action == null || action.equals("liste")) {

            List<Produit> produits =
                    lotService.trouverTousProduits();

            request.setAttribute("produits", produits);
            request.setAttribute("acteurConnecte", acteur);

            request.getRequestDispatcher(
                            "/produits/liste.jsp")
                    .forward(request, response);

            return;
        }

        // Formulaire d'ajout
        if (action.equals("ajouter")) {

            request.setAttribute("mode", "ajouter");

            request.getRequestDispatcher(
                            "/produits/formulaire.jsp")
                    .forward(request, response);

            return;
        }

        // Formulaire de modification
        if (action.equals("modifier")) {

            String idParam = request.getParameter("id");

            try {
                Long id = Long.parseLong(idParam);

                Produit produit =
                        lotService.trouverProduitParId(id);

                if (produit == null) {
                    response.sendRedirect(
                            request.getContextPath()
                                    + "/produits?message=introuvable");
                    return;
                }

                request.setAttribute("produit", produit);
                request.setAttribute("mode", "modifier");

                request.getRequestDispatcher(
                                "/produits/formulaire.jsp")
                        .forward(request, response);

            } catch (NumberFormatException e) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/produits?message=id_invalide");
            }

            return;
        }

        // Action inconnue
        response.sendRedirect(
                request.getContextPath() + "/produits");
    }

    // =========================================
    // POST : ACTIONS CRUD
    // =========================================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        Acteur acteur = verifierAdmin(request, response);

        if (acteur == null) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        // =====================================
        // CREATE : AJOUTER UN PRODUIT
        // =====================================

        if ("creer".equals(action)) {

            String reference =
                    request.getParameter("reference");

            String nom =
                    request.getParameter("nom");

            String description =
                    request.getParameter("description");

            try {

                Produit produit = new Produit(
                        reference,
                        nom,
                        description
                );

                lotService.creerProduit(produit);

                response.sendRedirect(
                        request.getContextPath()
                                + "/produits?message=creation_ok");

            } catch (RuntimeException e) {

                request.setAttribute("mode", "ajouter");
                request.setAttribute("reference", reference);
                request.setAttribute("nom", nom);
                request.setAttribute("description", description);
                request.setAttribute("erreur", e.getMessage());

                request.getRequestDispatcher(
                                "/produits/formulaire.jsp")
                        .forward(request, response);
            }

            return;
        }

        // =====================================
        // UPDATE : MODIFIER UN PRODUIT
        // =====================================

        if ("modifier".equals(action)) {

            String idParam =
                    request.getParameter("id");

            String reference =
                    request.getParameter("reference");

            String nom =
                    request.getParameter("nom");

            String description =
                    request.getParameter("description");

            try {

                Long id = Long.parseLong(idParam);

                Produit produit =
                        lotService.modifierProduit(
                                id,
                                reference,
                                nom,
                                description
                        );

                response.sendRedirect(
                        request.getContextPath()
                                + "/produits?message=modification_ok");

            } catch (RuntimeException e) {

                request.setAttribute("mode", "modifier");
                request.setAttribute("id", idParam);
                request.setAttribute("reference", reference);
                request.setAttribute("nom", nom);
                request.setAttribute("description", description);
                request.setAttribute("erreur", e.getMessage());

                request.getRequestDispatcher(
                                "/produits/formulaire.jsp")
                        .forward(request, response);
            }

            return;
        }

        // =====================================
        // DELETE : SUPPRIMER UN PRODUIT
        // =====================================

        if ("supprimer".equals(action)) {

            String idParam =
                    request.getParameter("id");

            try {

                Long id = Long.parseLong(idParam);

                lotService.supprimerProduit(id);

                response.sendRedirect(
                        request.getContextPath()
                                + "/produits?message=suppression_ok");

            } catch (RuntimeException e) {

                String message = "suppression_erreur";

                response.sendRedirect(
                        request.getContextPath()
                                + "/produits?message=" + message);
            }

            return;
        }

        // Action inconnue
        response.sendRedirect(
                request.getContextPath() + "/produits");
    }
}
