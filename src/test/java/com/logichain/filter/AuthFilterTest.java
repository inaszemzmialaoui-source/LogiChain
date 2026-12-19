package com.logichain.filter;

import com.logichain.entity.Acteur;
import com.logichain.securite.PolitiqueAcces;
import com.logichain.securite.SessionActeur;
import com.logichain.service.PorteeService;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.Echange;
import com.logichain.testutil.Navigateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AuthFilterTest {

    private final Set<Long> inactifs = new HashSet<>();
    private AuthFilter filtre;
    private final Acteur admin = Donnees.acteur(1, "Admin", "admin@demo.ma", "ADMIN");

    @BeforeEach
    void init() {
        filtre = new AuthFilter(new PorteeService(null, PolitiqueAcces.parDefaut()), id -> !inactifs.contains(id));
    }

    private Echange executer(Navigateur nav, String methode, String chemin) throws Exception {
        Echange e = "POST".equals(methode) ? nav.post(chemin) : nav.get(chemin);
        filtre.doFilter(e.req, e.resp, e.chaine);
        return e;
    }

    @Test
    void utilisateurNonConnecteEstRedirigeVersLaConnexion() throws Exception {
        Echange e = executer(new Navigateur(), "GET", "/lots");
        assertTrue(e.bloquee());
        assertEquals("/login", e.redirectionRelative());
    }

    @Test
    void laRedirectionVersLaConnexionVautPourToutesLesMethodes() throws Exception {
        Navigateur nav = new Navigateur();
        assertEquals("/login", executer(nav, "GET", "/lots/historique").redirectionRelative());
        assertEquals("/login", executer(nav, "POST", "/transport/etape").redirectionRelative());
    }

    @Test
    void sessionSansActeurNEstPasUneConnexion() throws Exception {
        Navigateur nav = new Navigateur();
        nav.get("/x").req.getSession(true).setAttribute("autre", "valeur");
        assertTrue(executer(nav, "GET", "/lots").bloquee());
    }

    @Test
    void utilisateurConnectePasseEtRecoitLesEntetesAntiCache() throws Exception {
        Echange e = executer(new Navigateur().connecte(admin), "GET", "/lots");
        assertTrue(e.chaineAppelee);
        assertNull(e.redirection);
        assertTrue(e.entetes.get("Cache-Control").contains("no-store"));
        assertEquals("DENY", e.entetes.get("X-Frame-Options"));
    }

    @Test
    void lesPagesPubliquesRestentAccessiblesSansConnexion() throws Exception {
        for (String c : new String[]{"/index.jsp", "/login", "/logout", "/css/logichain-c.css", "/erreur/403.jsp", "/erreur/404.jsp"}) {
            Echange e = executer(new Navigateur(), "GET", c);
            assertTrue(e.chaineAppelee, c);
            assertNull(e.redirection, c);
        }
    }

    @Test
    void lesContournementsDeCheminNeDonnentPasAccesAuxPagesProtegees() throws Exception {
        for (String c : new String[]{"/css/../lots", "/Lots", "/lots;jsessionid=abc", "//lots", "/erreur/../admin/acteurs"}) {
            assertTrue(executer(new Navigateur(), "GET", c).bloquee(), c);
        }
    }

    @Test
    void compteDesactiveApresConnexionPerdLAccesImmediatementEtLaSessionEstDetruite() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        assertTrue(executer(nav, "GET", "/lots").chaineAppelee);
        inactifs.add(admin.getId());
        Echange e = executer(nav, "GET", "/lots");
        assertTrue(e.bloquee());
        assertEquals("/login", e.redirectionRelative());
        assertTrue(nav.derniereSession().estInvalidee());
    }

    @Test
    void echecDeVerificationDuCompteRefuseParPrecaution() throws Exception {
        filtre = new AuthFilter(new PorteeService(null, PolitiqueAcces.parDefaut()), id -> { throw new IllegalStateException("base HS"); });
        assertTrue(executer(new Navigateur().connecte(admin), "GET", "/lots").bloquee());
    }

    @Test
    void exposeLeContexteAuxJsp() throws Exception {
        Echange e = executer(new Navigateur().connecte(admin), "GET", "/accueil");
        assertEquals("Admin", e.attributs.get("ctxNom"));
        assertEquals("Administrateur", e.attributs.get("ctxRoleLibelle"));
        assertNotNull(e.attributs.get("ctxMenu"));
        assertFalse(((String) e.attributs.get("ctxCsrf")).isBlank());
    }

    @Test
    void utilisateurDejaConnecteQuiOuvreLaPageDeConnexionVaAlAccueil() throws Exception {
        Echange e = executer(new Navigateur().connecte(admin), "GET", "/index.jsp");
        assertEquals("/accueil", e.redirectionRelative());
        Echange apresDeconnexion = new Navigateur().connecte(admin).get("/index.jsp").query("deconnecte=1").param("deconnecte", "1");
        filtre.doFilter(apresDeconnexion.req, apresDeconnexion.resp, apresDeconnexion.chaine);
        assertTrue(apresDeconnexion.chaineAppelee);
    }

    @Test
    void jetonCsrfStableDansLaSession() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        String j1 = (String) executer(nav, "GET", "/accueil").attributs.get("ctxCsrf");
        String j2 = (String) executer(nav, "GET", "/accueil").attributs.get("ctxCsrf");
        assertEquals(j1, j2);
        assertTrue(SessionActeur.jetonValide(nav.derniereSession(), j1));
        assertFalse(SessionActeur.jetonValide(nav.derniereSession(), j1 + "x"));
        assertFalse(SessionActeur.jetonValide(nav.derniereSession(), null));
    }
}
