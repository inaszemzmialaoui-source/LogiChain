package com.logichain.testutil;

import com.logichain.entity.Acteur;
import com.logichain.securite.SessionActeur;
import jakarta.servlet.http.HttpSession;

import java.util.concurrent.atomic.AtomicInteger;

/** Simule un navigateur : il conserve le « cookie de session » d'une requête à l'autre. */
public class Navigateur {

    private static final AtomicInteger COMPTEUR = new AtomicInteger();
    private FausseSession session;

    /** Ancienne session conservée pour vérifier qu'elle n'ouvre plus d'accès après déconnexion. */
    public FausseSession derniereSession() { return session; }

    HttpSession session(boolean creer) {
        if (session != null && !session.estInvalidee()) return session;
        if (!creer) return null;
        session = new FausseSession("S" + COMPTEUR.incrementAndGet());
        return session;
    }

    HttpSession sessionActive() { return session != null && !session.estInvalidee() ? session : null; }

    public Echange get(String chemin) { return new Echange(this, "GET", chemin); }

    public Echange post(String chemin) { return new Echange(this, "POST", chemin); }

    /** Ouvre directement une session authentifiée (équivalent d'une connexion réussie). */
    public Navigateur connecte(Acteur acteur) {
        FausseSession s = (FausseSession) session(true);
        SessionActeur.ecrire(s, acteur);
        return this;
    }

    /** Rejoue un « vieux cookie » : le navigateur ré-adresse une session précédemment invalidée. */
    public Navigateur avecCookieDe(FausseSession ancienne) {
        this.session = ancienne;
        return this;
    }
}
