package com.logichain.testutil;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Une requête HTTP simulée et sa réponse, avec tout ce que le code testé en a fait.
 * Les interfaces servlet sont simulées par java.lang.reflect.Proxy : aucun framework de mock n'est requis.
 */
public class Echange {

    public static final String CONTEXTE = "/logichain";

    // Entrées
    private final Navigateur navigateur;
    private final String methode;
    private final String servletPath;
    private String queryString;
    private DispatcherType dispatcher = DispatcherType.REQUEST;
    private final Map<String, List<String>> parametres = new HashMap<>();
    public final Map<String, Object> attributs = new HashMap<>();

    // Sorties
    public String redirection;
    public Integer erreur;
    public Integer statut;
    public String forward;
    public final Map<String, String> entetes = new LinkedHashMap<>();
    public boolean chaineAppelee;
    /** Renseigné par ChaineSecurite : la requête a traversé tous les filtres jusqu'à la servlet. */
    public boolean servletAtteinte;

    public HttpServletRequest req;
    public HttpServletResponse resp;
    public final FilterChain chaine = (rq, rs) -> chaineAppelee = true;

    Echange(Navigateur navigateur, String methode, String servletPath) {
        this.navigateur = navigateur;
        this.methode = methode;
        this.servletPath = servletPath;
        construire();
    }

    public Echange param(String nom, String... valeurs) {
        // Comme en HTTP, un paramètre répété s'accumule (roles=A&roles=B).
        List<String> existantes = parametres.computeIfAbsent(nom, k -> new ArrayList<>());
        existantes.addAll(List.of(valeurs));
        return this;
    }

    public Echange attr(String nom, Object valeur) { attributs.put(nom, valeur); return this; }

    public Echange query(String qs) { this.queryString = qs; return this; }

    public Echange dispatcher(DispatcherType type) { this.dispatcher = type; return this; }

    public DispatcherType typeDispatcher() { return dispatcher; }

    public String chemin() { return servletPath; }

    /** Position de la redirection sans le contexte, ex. « /index.jsp?next=... ». */
    public String redirectionRelative() {
        return redirection == null ? null : redirection.substring(CONTEXTE.length());
    }

    private void construire() {
        InvocationHandler hReq = (proxy, m, args) -> {
            switch (m.getName()) {
                case "getSession":
                    return navigateur.session(args != null && args.length == 1 ? (Boolean) args[0] : true);
                case "getServletPath": return servletPath;
                case "getPathInfo": return null;
                case "getContextPath": return CONTEXTE;
                case "getMethod": return methode;
                case "getQueryString": return queryString;
                case "getRequestURI": return CONTEXTE + servletPath;
                case "getRemoteAddr": return "127.0.0.1";
                case "getDispatcherType": return dispatcher;
                case "getParameter": {
                    List<String> v = parametres.get((String) args[0]);
                    return v == null || v.isEmpty() ? null : v.get(0);
                }
                case "getParameterValues": {
                    List<String> v = parametres.get((String) args[0]);
                    return v == null ? null : v.toArray(new String[0]);
                }
                case "getAttribute": return attributs.get((String) args[0]);
                case "setAttribute": attributs.put((String) args[0], args[1]); return null;
                case "removeAttribute": attributs.remove((String) args[0]); return null;
                case "setCharacterEncoding": return null;
                case "getRequestDispatcher": {
                    String cible = (String) args[0];
                    return Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{RequestDispatcher.class},
                            (p, mm, aa) -> { if (mm.getName().equals("forward")) forward = cible; return null; });
                }
                default: return defaut(m);
            }
        };
        req = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, hReq);

        InvocationHandler hResp = (proxy, m, args) -> {
            switch (m.getName()) {
                case "sendRedirect": redirection = (String) args[0]; return null;
                case "sendError": erreur = (Integer) args[0]; return null;
                case "setStatus": statut = (Integer) args[0]; return null;
                case "setHeader": entetes.put((String) args[0], (String) args[1]); return null;
                default: return defaut(m);
            }
        };
        resp = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HttpServletResponse.class}, hResp);
    }

    private static Object defaut(java.lang.reflect.Method m) {
        Class<?> t = m.getReturnType();
        if (t == boolean.class) return false;
        if (t == int.class) return 0;
        if (t == long.class) return 0L;
        return null;
    }

    /** Vrai si la requête a été arrêtée par le filtre (redirection, 403...) sans appeler la suite de la chaîne. */
    public boolean bloquee() { return !chaineAppelee; }

    public HttpSession sessionCourante() { return navigateur.sessionActive(); }
}
