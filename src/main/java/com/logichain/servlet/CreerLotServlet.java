
package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.entity.Lot;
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
import java.time.LocalDate;
import java.util.List;

@WebServlet("/lots/creer")
public class CreerLotServlet extends HttpServlet {

    @Inject
    private LotService lotService;

    // =========================
    // VERIFICATION DES DROITS
    // =========================

    private boolean peutCreerLot(Acteur acteur) {
        return acteur != null
                && (acteur.possedeRole("ADMIN")
                || acteur.possedeRole("FOURNISSEUR"));
    }

    // =========================
    // AFFICHER LE FORMULAIRE
    // =========================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Acteur acteur = recupererActeur(request);

        if (acteur == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        // ADMIN et FOURNISSEUR peuvent créer un lot
        if (!peutCreerLot(acteur)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Vous n'avez pas le droit de créer un lot.");
            return;
        }

        afficherFormulaire(request, response);
    }

    // =========================
    // ENREGISTRER LE LOT
    // =========================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Acteur acteur = recupererActeur(request);

        if (acteur == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        // Vérification de sécurité également au POST
        if (!peutCreerLot(acteur)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Vous n'avez pas le droit de créer un lot.");
            return;
        }

        String numero = request.getParameter("numero");
        String produitIdParam = request.getParameter("produitId");
        String quantiteParam = request.getParameter("quantite");
        String dateParam = request.getParameter("dateFabrication");

        // Vérification du numéro
        if (numero == null || numero.trim().isEmpty()) {
            erreur(request, response,
                    "Le numéro du lot est obligatoire.");
            return;
        }

        numero = numero.trim();

        if (numero.length() > 50) {
            erreur(request, response,
                    "Le numéro du lot ne doit pas dépasser 50 caractères.");
            return;
        }

        // Vérification de l'unicité
        if (lotService.trouverParNumero(numero) != null) {
            erreur(request, response,
                    "Ce numéro de lot existe déjà.");
            return;
        }

        // Vérification du produit
        if (produitIdParam == null
                || produitIdParam.trim().isEmpty()) {
            erreur(request, response,
                    "Veuillez sélectionner un produit.");
            return;
        }

        // Vérification de la quantité
        int quantite;

        try {
            quantite = Integer.parseInt(quantiteParam);

            if (quantite <= 0) {
                erreur(request, response,
                        "La quantité doit être supérieure à zéro.");
                return;
            }

        } catch (NumberFormatException e) {
            erreur(request, response,
                    "La quantité saisie est invalide.");
            return;
        }

        // Vérification de la date
        LocalDate dateFabrication;

        try {
            dateFabrication = LocalDate.parse(dateParam);

            if (dateFabrication.isAfter(LocalDate.now())) {
                erreur(request, response,
                        "La date de fabrication ne peut pas être dans le futur.");
                return;
            }

        } catch (Exception e) {
            erreur(request, response,
                    "La date de fabrication est invalide.");
            return;
        }

        // Vérification et récupération du produit choisi
        Produit produit;

        try {
            Long produitId = Long.parseLong(produitIdParam);
            produit = lotService.trouverProduitParId(produitId);

        } catch (NumberFormatException e) {
            erreur(request, response,
                    "Le produit sélectionné est invalide.");
            return;
        }

        if (produit == null) {
            erreur(request, response,
                    "Le produit sélectionné n'existe pas.");
            return;
        }

        // Création du lot
        Lot lot = new Lot(
                numero,
                produit,
                quantite,
                dateFabrication
        );

        try {
            lotService.creer(lot);

            // Redirection après succès
            response.sendRedirect(
                    request.getContextPath() + "/lots");

        } catch (Exception e) {
            e.printStackTrace();

            erreur(request, response,
                    "Une erreur est survenue lors de la création du lot.");
        }
    }

    // =========================
    // UTILITAIRES
    // =========================

    private Acteur recupererActeur(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        return (Acteur) session.getAttribute("acteurConnecte");
    }

    private void afficherFormulaire(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        List<Produit> produits =
                lotService.trouverTousProduits();

        request.setAttribute("produits", produits);

        request.getRequestDispatcher("/lots/creer.jsp")
                .forward(request, response);
    }

    private void erreur(HttpServletRequest request,
                        HttpServletResponse response,
                        String message)
            throws ServletException, IOException {

        request.setAttribute("erreur", message);
        afficherFormulaire(request, response);
    }
}
