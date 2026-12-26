
package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.service.AuthentificationService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Inject
    private AuthentificationService authentificationService;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/auth/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String motDePasse = request.getParameter("motDePasse");

        Acteur acteur =
                authentificationService.connecter(email, motDePasse);

        if (acteur == null) {
            request.setAttribute("erreur",
                    "Email ou mot de passe incorrect.");

            request.getRequestDispatcher("/auth/login.jsp")
                    .forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);

        // Évite de conserver un ancien identifiant de session.
        request.changeSessionId();

        session.setAttribute("acteurConnecte", acteur);
        session.setAttribute("acteurId", acteur.getId());
        session.setAttribute("acteurNom", acteur.getNom());
        session.setAttribute("roles", acteur.getRoles());

        response.sendRedirect(
                request.getContextPath() + "/accueil"
        );
    }
}
