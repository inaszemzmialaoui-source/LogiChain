package com.logichain.servlet;

import com.logichain.dto.LivraisonClientDto;
import com.logichain.entity.Acteur;
import com.logichain.entity.EtatLot;
import com.logichain.service.LivraisonService;
import com.logichain.service.LotService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Fusion des versions des parties A et B.
 *
 *  - /entrepot/livraison (GET)  : formulaire de livraison (partie B)
 *  - /entrepot/livraison (POST) : avec clientId, livraison complète (B) ; sans clientId, passage direct à LIVRE (A)
 *  - /client/mes-livraisons (GET) : livraisons du client connecté (partie B)
 *
 * ATTENTION : le chemin de A ne crée pas de fiche dans la table livraison. Un lot livré ainsi
 * n'a ni client ni quantité enregistrés, donc le rappel ne retrouve pas ses clients.
 * Mettre LIVRAISON_RAPIDE_ACTIVE à false une fois la page de A alignée sur le formulaire de B.
 */
@WebServlet({"/entrepot/livraison", "/client/mes-livraisons"})
public class LivraisonServlet extends HttpServlet {

    private static final String CHEMIN_CLIENT = "/client/mes-livraisons";
    private static final String ROLE_ENTREPOT = "ENTREPOT";
    private static final boolean LIVRAISON_RAPIDE_ACTIVE = true;

    @Inject
    private LivraisonService livraisonService;   // partie B

    @Inject
    private LotService lotService;               // partie A

    // ---------------------------------------------------------------- GET

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (CHEMIN_CLIENT.equals(req.getServletPath())) {
            afficherMesLivraisons(req, resp);
            return;
        }
        if (acteurEntrepot(req, resp) == null) {
            return;   // réponse d'erreur déjà envoyée
        }
        if ("1".equals(req.getParameter("succes"))) {
            req.setAttribute("message", "Livraison enregistrée.");
        }
        afficherFormulaire(req, resp);
    }

    // ---------------------------------------------------------------- POST

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");   // avant toute lecture de paramètre

        if (CHEMIN_CLIENT.equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);   // la page du client est en lecture seule
            return;
        }

        Acteur acteur = acteurEntrepot(req, resp);
        if (acteur == null) {
            return;
        }

        boolean sansClient = req.getParameter("clientId") == null;
        if (LIVRAISON_RAPIDE_ACTIVE && sansClient) {
            livrerSansDetail(req, resp, acteur);      // comportement de la partie A
        } else {
            enregistrerLivraison(req, resp);          // comportement de la partie B
        }
    }

    // ---------------------------------------------------------------- partie A (conservée)

    private void livrerSansDetail(HttpServletRequest request, HttpServletResponse response, Acteur acteur)
            throws ServletException, IOException {
        try {
            Long lotId = Long.valueOf(request.getParameter("lotId"));
            Long acteurId = acteur.getId();

            lotService.transitionner(lotId, EtatLot.LIVRE, acteurId, ROLE_ENTREPOT);

            response.sendRedirect(request.getContextPath() + "/lots");

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());

        } catch (Exception e) {
            throw new ServletException("Erreur lors de la livraison du lot.", e);
        }
    }

    // ---------------------------------------------------------------- partie B

    private void enregistrerLivraison(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String lotBrut = req.getParameter("lotId");
        String clientBrut = req.getParameter("clientId");
        String quantiteBrute = req.getParameter("quantite");
        String dateBrute = req.getParameter("dateLivraison");
        try {
            livraisonService.enregistrer(lireLong(lotBrut, "Lot invalide."), lireLong(clientBrut, "Client invalide."),
                    lireQuantite(quantiteBrute), lireDate(dateBrute));
            resp.sendRedirect(req.getContextPath() + "/entrepot/livraison?succes=1");   // évite le double envoi au rafraîchissement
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

    // ---------------------------------------------------------------- contrôle d'accès (partie A, session de C)

    /** Renvoie l'acteur de l'entrepôt connecté, ou null après avoir envoyé l'erreur 401 ou 403. */
    private Acteur acteurEntrepot(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return null;
        }
        Acteur acteur = (Acteur) session.getAttribute("acteurConnecte");
        if (acteur == null || !acteur.possedeRole(ROLE_ENTREPOT)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux utilisateurs de l'entrepôt.");
            return null;
        }
        return acteur;
    }

    // ---------------------------------------------------------------- lecture des paramètres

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