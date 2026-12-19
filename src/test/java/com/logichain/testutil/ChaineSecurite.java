package com.logichain.testutil;

import com.logichain.entity.Acteur;
import com.logichain.filter.AuthFilter;
import com.logichain.filter.AuthentificationFilter;
import com.logichain.filter.PorteeFilter;
import com.logichain.filter.RoleFilter;
import com.logichain.securite.Chemins;
import com.logichain.service.ActeurService;
import com.logichain.service.AuthentificationService;
import com.logichain.service.ContexteUtilisateur;
import com.logichain.service.PasswordUtil;
import com.logichain.service.PorteeService;
import com.logichain.servlet.AccueilServlet;
import com.logichain.servlet.ActeurServlet;
import com.logichain.servlet.LoginServlet;
import com.logichain.servlet.LogoutServlet;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Reproduit le comportement du conteneur de servlets pour l'application intégrée : mappings des filtres
 * (/* pour les filtres d'authentification et de rôles ; /lots, /transport/*, /entrepot/* pour PorteeFilter,
 * en REQUEST et FORWARD) et des servlets réelles de A (LoginServlet, LogoutServlet) et de C.
 * Ordre par défaut : AuthentificationFilter (A) -> AuthFilter -> RoleFilter -> PorteeFilter -> servlet.
 */
public class ChaineSecurite {

    private final ActeurRepositoryMemoire repo;
    private final PorteeService portee;
    private final boolean filtreDeAAvant;

    public ChaineSecurite(ActeurRepositoryMemoire repo, PorteeService portee) { this(repo, portee, true); }

    /** @param filtreDeAAvant false : le filtre d'authentification de A s'exécute après ceux de la partie C. */
    public ChaineSecurite(ActeurRepositoryMemoire repo, PorteeService portee, boolean filtreDeAAvant) {
        this.repo = repo;
        this.portee = portee;
        this.filtreDeAAvant = filtreDeAAvant;
    }

    public Echange executer(Echange e) throws Exception {
        FilterChain terminal = (rq, rs) -> {
            e.servletAtteinte = true;
            appelerServlet(e);
        };
        String chemin = Chemins.chemin(e.req);
        boolean porteeFiltre = chemin.equals("/lots") || chemin.startsWith("/lots/")
                || chemin.startsWith("/transport/") || chemin.startsWith("/entrepot/");

        FilterChain etapePortee = porteeFiltre
                ? (rq, rs) -> new PorteeFilter(portee).doFilter(rq, rs, terminal)
                : terminal;
        if (e.typeDispatcher() == DispatcherType.FORWARD) {
            etapePortee.doFilter(e.req, e.resp);
            return e;
        }
        List<Filter> filtres = new ArrayList<>();
        Filter filtreA = new AuthentificationFilter();
        Filter authC = new AuthFilter(portee, repo::estActif);
        Filter roleC = new RoleFilter(portee);
        if (filtreDeAAvant) { filtres.add(filtreA); filtres.add(authC); filtres.add(roleC); }
        else { filtres.add(authC); filtres.add(roleC); filtres.add(filtreA); }

        FilterChain suite = etapePortee;
        for (int i = filtres.size() - 1; i >= 0; i--) {
            Filter f = filtres.get(i);
            FilterChain suivante = suite;
            suite = (rq, rs) -> f.doFilter(rq, rs, suivante);
        }
        suite.doFilter(e.req, e.resp);
        return e;
    }

    private void appelerServlet(Echange e) throws IOException, jakarta.servlet.ServletException {
        switch (Chemins.chemin(e.req)) {
            case "/login": {
                LoginServlet servlet = new LoginServlet();
                injecter(servlet, "authentificationService", serviceDeConnexionDeA());
                servlet.service(e.req, e.resp);
                break;
            }
            case "/logout":
                new LogoutServlet().service(e.req, e.resp);
                break;
            case "/admin/acteurs":
                new ActeurServlet(new ActeurService(repo, new ContexteUtilisateur(e.req))).service(e.req, e.resp);
                break;
            case "/accueil":
                new AccueilServlet(portee).service(e.req, e.resp);
                break;
            default:
                break;   // servlets de A et B : hors périmètre, on constate seulement qu'elles sont atteintes
        }
    }

    /** AuthentificationService de A, avec la recherche d'acteur remplacée par le dépôt en mémoire (même vérification du haché). */
    private AuthentificationService serviceDeConnexionDeA() {
        return new AuthentificationService() {
            @Override
            public Acteur connecter(String email, String motDePasse) {
                if (email == null || motDePasse == null) return null;
                return repo.parEmail(email).filter(a -> PasswordUtil.verify(motDePasse.toCharArray(), a.getMotDePasse())).orElse(null);
            }
        };
    }

    private static void injecter(Object cible, String champ, Object valeur) {
        try {
            Field f = cible.getClass().getDeclaredField(champ);
            f.setAccessible(true);
            f.set(cible, valeur);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
