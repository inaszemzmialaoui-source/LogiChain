package com.logichain.service;

import com.logichain.entity.Acteur;
import com.logichain.securite.SessionActeur;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.FausseSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Compatibilité avec les parties A et B, vérifiable sans elles : les noms d'attributs de session et l'API
 * de l'entité Acteur que les servlets de A utilisent (session.getAttribute("acteurConnecte"), possedeRole(...)).
 * Les tests d'intégration réels (servlets de A et B déployées) sont décrits dans le README.
 */
class CompatibiliteContratSessionTest {

    @Test
    void nomsDAttributsDeSessionIdentiquesACeuxDeLaPartieA() {
        assertEquals("acteurConnecte", SessionActeur.ACTEUR);
        assertEquals("acteurId", SessionActeur.ID);
        assertEquals("acteurNom", SessionActeur.NOM);
        assertEquals("roles", SessionActeur.ROLES);
    }

    @Test
    void laSessionEcritePourLaPartieCEstLisibleCommeLeFontLesServletsDeA() {
        FausseSession s = new FausseSession("S");
        Acteur acteur = Donnees.acteur(5, "Trans", "t@demo.ma", "TRANSPORTEUR");
        SessionActeur.ecrire(s, acteur);
        // Code équivalent à celui de EtapeTransportServlet (partie A)
        Acteur lu = (Acteur) s.getAttribute("acteurConnecte");
        assertNotNull(lu);
        assertTrue(lu.possedeRole("TRANSPORTEUR"));
        assertEquals(5L, lu.getId());
        assertFalse(lu.possedeRole("ADMIN"));
    }

    @Test
    void sessionDeLaPartieAEstLisibleParLaPartieC() {
        FausseSession s = new FausseSession("S");
        s.setAttribute("acteurConnecte", Donnees.acteur(9, "Admin", "a@demo.ma", "ADMIN"));   // comme LoginServlet de A
        assertEquals(9L, new ContexteUtilisateur(new com.logichain.testutil.Navigateur().avecCookieDe(s).get("/x").req).id());
    }
}
