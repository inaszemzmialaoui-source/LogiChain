package com.logichain.filter;

import com.logichain.securite.PolitiqueAcces;
import com.logichain.service.PorteeService;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.Echange;
import com.logichain.testutil.Navigateur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleFilterTest {

    private final RoleFilter filtre = new RoleFilter(new PorteeService(null, PolitiqueAcces.parDefaut()));

    private Echange executer(String role, String chemin) throws Exception {
        Navigateur nav = new Navigateur();
        if (role != null) nav.connecte(Donnees.acteur(1, "U", "u@demo.ma", role));
        Echange e = nav.get(chemin);
        filtre.doFilter(e.req, e.resp, e.chaine);
        return e;
    }

    @Test
    void accesAutoriseSelonLeRole() throws Exception {
        assertTrue(executer("ADMIN", "/admin/acteurs").chaineAppelee);
        assertTrue(executer("TRANSPORTEUR", "/transport/etape").chaineAppelee);
        assertTrue(executer("ENTREPOT", "/entrepot/reception").chaineAppelee);
        assertTrue(executer("CLIENT", "/client/mes-livraisons").chaineAppelee);
        assertTrue(executer("FOURNISSEUR", "/lots/creer").chaineAppelee);
        assertTrue(executer("GESTIONNAIRE", "/rappel/cloturer").chaineAppelee);
        assertTrue(executer("CLIENT", "/lots").chaineAppelee);
    }

    @Test
    void accesRefuseSelonLeRole() throws Exception {
        for (String[] cas : new String[][]{
                {"CLIENT", "/admin/acteurs"}, {"TRANSPORTEUR", "/admin/acteurs.jsp"}, {"FOURNISSEUR", "/admin/acteurs"},
                {"ENTREPOT", "/produits"}, {"CLIENT", "/transport/etape"}, {"ADMIN", "/transport/etape"},
                {"FOURNISSEUR", "/entrepot/livraison"}, {"ENTREPOT", "/client/mes-livraisons"},
                {"CLIENT", "/lots/creer"}, {"TRANSPORTEUR", "/rappel/cloturer"}}) {
            Echange e = executer(cas[0], cas[1]);
            assertEquals(403, e.erreur, cas[0] + " sur " + cas[1]);
            assertTrue(e.bloquee(), cas[0] + " sur " + cas[1]);
        }
    }

    @Test
    void utilisateurNonConnecteEstRedirigeMemeSiAuthFilterNEstPasPasseAvant() throws Exception {
        Echange e = executer(null, "/admin/acteurs");
        assertTrue(e.bloquee());
        assertNull(e.erreur);
        assertEquals("/login", e.redirectionRelative());
    }

    @Test
    void pagesPubliquesPassent() throws Exception {
        assertTrue(executer(null, "/index.jsp").chaineAppelee);
        assertTrue(executer(null, "/erreur/403.jsp").chaineAppelee);
    }

    @Test
    void contournementsDeCasseEtDeSegmentsRefuses() throws Exception {
        assertEquals(403, executer("CLIENT", "/ADMIN/acteurs").erreur);
        assertEquals(403, executer("CLIENT", "/lots/../admin/acteurs").erreur);
        assertEquals(403, executer("CLIENT", "/admin;x=1/acteurs").erreur);
    }

    @Test
    void roleAbsentDeLaSessionRefuseLesPagesRestreintes() throws Exception {
        Navigateur nav = new Navigateur().connecte(Donnees.acteur(1, "Sans rôle", "s@demo.ma"));
        Echange e = nav.get("/admin/acteurs");
        filtre.doFilter(e.req, e.resp, e.chaine);
        assertEquals(403, e.erreur);
    }
}
