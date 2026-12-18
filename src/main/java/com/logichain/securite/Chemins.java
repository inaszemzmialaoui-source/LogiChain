package com.logichain.securite;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/** Calcul et normalisation des chemins applicatifs (indépendants du context-path). */
public final class Chemins {

    private Chemins() { }

    /** servletPath + pathInfo : forme décodée et normalisée par le conteneur (sans paramètres ;jsessionid). */
    public static String chemin(HttpServletRequest req) {
        String sp = req.getServletPath();
        String pi = req.getPathInfo();
        if (sp == null) sp = "";
        return normaliser(sp + (pi == null ? "" : pi));
    }

    /** Minuscules, sans paramètre de chemin, '//' réduits, segments '.' et '..' résolus, sans '/' final. */
    public static String normaliser(String brut) {
        if (brut == null || brut.isEmpty()) return "/";
        String s = brut;
        int pv = s.indexOf(';');
        if (pv >= 0) s = s.substring(0, pv);
        s = s.replace('\\', '/').toLowerCase(Locale.ROOT);
        Deque<String> segments = new ArrayDeque<>();
        for (String seg : s.split("/")) {
            if (seg.isEmpty() || seg.equals(".")) continue;
            if (seg.equals("..")) { if (!segments.isEmpty()) segments.removeLast(); continue; }
            segments.addLast(seg);
        }
        return segments.isEmpty() ? "/" : "/" + String.join("/", segments);
    }
}
